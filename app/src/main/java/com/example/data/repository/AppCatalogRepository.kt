package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.example.data.cache.AppIconCache
import com.example.domain.compatibility.AppCompatibilityChecker
import com.example.domain.model.InstalledAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads installed launchable applications strictly through Android PackageManager using
 * manifest-declared `<queries>` visibility (no QUERY_ALL_PACKAGES permission).
 */
class AppCatalogRepository(private val context: Context) {

    suspend fun loadInstalledApps(includeSystemApps: Boolean = false): List<InstalledAppInfo> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val seenPackages = mutableMapOf<String, InstalledAppInfo>()

            val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }

            val resolved = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.queryIntentActivities(
                        mainIntent,
                        PackageManager.ResolveInfoFlags.of(0)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    pm.queryIntentActivities(mainIntent, 0)
                }
            } catch (_: Exception) {
                emptyList()
            }

            for (resolveInfo in resolved) {
                val appInfo = resolveInfo.activityInfo?.applicationInfo ?: continue
                val pkg = appInfo.packageName ?: continue
                if (pkg == context.packageName || seenPackages.containsKey(pkg)) continue

                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                    (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0

                if (isSystem && !includeSystemApps && !AppCompatibilityChecker.isKnownBusinessPackage(pkg)) {
                    continue
                }

                val info = buildAppInfo(pm, pkg, appInfo, isSystem)
                seenPackages[pkg] = info
            }

            // Ensure any explicitly queried business packages are included if installed
            for (pkg in AppCompatibilityChecker.featuredBusinessPackages()) {
                if (seenPackages.containsKey(pkg)) continue
                try {
                    val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
                    } else {
                        @Suppress("DEPRECATION")
                        pm.getApplicationInfo(pkg, 0)
                    }
                    val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                        (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
                    seenPackages[pkg] = buildAppInfo(pm, pkg, appInfo, isSystem)
                } catch (_: PackageManager.NameNotFoundException) {
                    // Not installed; omit from installed list
                } catch (_: Exception) {
                    // Visibility restriction; safely skip
                }
            }

            seenPackages.values.sortedWith(
                compareBy<InstalledAppInfo>(
                    { !AppCompatibilityChecker.isKnownBusinessPackage(it.packageName) },
                    { it.compatibility.ordinal },
                    { it.appName.lowercase() }
                )
            )
        }

    fun launchInstalledApp(packageName: String): Boolean {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun buildAppInfo(
        pm: PackageManager,
        packageName: String,
        appInfo: ApplicationInfo,
        isSystem: Boolean
    ): InstalledAppInfo {
        val label = try {
            pm.getApplicationLabel(appInfo).toString().ifBlank { packageName }
        } catch (_: Exception) {
            packageName
        }

        val icon = try {
            pm.getApplicationIcon(appInfo).also {
                AppIconCache.putIfAbsent(packageName, it)
            }
        } catch (_: Exception) {
            null
        }

        val versionName = try {
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, 0)
            }
            pkgInfo.versionName.orEmpty().ifBlank { "—" }
        } catch (_: Exception) {
            "—"
        }

        val report = AppCompatibilityChecker.evaluate(
            packageName = packageName,
            appName = label,
            isInstalled = true,
            isSystemApp = isSystem
        )

        return InstalledAppInfo(
            packageName = packageName,
            appName = label,
            versionName = versionName,
            icon = icon,
            isSystemApp = isSystem,
            category = report.category,
            compatibility = report.status,
            supportedMethods = report.supportedMethods,
            maxRealisticInstances = report.realisticLimitSummary,
            compatibilityNotes = report.technicalNotes
        )
    }
}
