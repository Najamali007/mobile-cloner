package com.example.data.storage

import android.content.Context
import android.os.Environment
import android.os.StatFs
import com.example.data.local.AppDatabase
import com.example.domain.model.StorageSnapshot
import java.io.File
import kotlin.math.max

/**
 * Reads genuine device data-partition storage stats via StatFs and sizes strictly owned by this app.
 * Never attempts to inspect private directories belonging to third-party applications.
 */
class StorageInfoProvider(private val context: Context) {

    fun collectSnapshot(trackedAccountsCount: Int): StorageSnapshot {
        val statFs = try {
            StatFs(Environment.getDataDirectory().absolutePath)
        } catch (_: Exception) {
            null
        }

        val totalBytes = statFs?.totalBytes ?: 0L
        val availableBytes = statFs?.availableBytes ?: 0L
        val usedBytes = max(0L, totalBytes - availableBytes)

        val dbFile = context.getDatabasePath(AppDatabase.DATABASE_NAME)
        val dbWal = File(dbFile.path + "-wal")
        val dbShm = File(dbFile.path + "-shm")
        val dbSize = safeFileSize(dbFile) + safeFileSize(dbWal) + safeFileSize(dbShm)

        val cacheSize = directorySize(context.cacheDir)
        val filesSize = directorySize(context.filesDir)

        return StorageSnapshot(
            totalDeviceBytes = totalBytes,
            availableDeviceBytes = availableBytes,
            usedDeviceBytes = usedBytes,
            appDatabaseBytes = dbSize,
            appCacheBytes = cacheSize,
            appFilesBytes = filesSize,
            trackedAccountsCount = trackedAccountsCount,
            permissionBoundaryNote = "Android sandboxes each app and Work Profile. Multi Business Cloner reads only device-wide free/total capacity and its own local database/cache without requesting storage permissions."
        )
    }

    fun clearAppCache(): Boolean {
        return try {
            deleteChildren(context.cacheDir)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun safeFileSize(file: File?): Long {
        return if (file != null && file.exists() && file.isFile) file.length() else 0L
    }

    private fun directorySize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var total = 0L
        val children = dir.listFiles() ?: return 0L
        for (child in children) {
            total += if (child.isDirectory) directorySize(child) else child.length()
        }
        return total
    }

    private fun deleteChildren(dir: File?) {
        if (dir == null || !dir.exists()) return
        dir.listFiles()?.forEach { child ->
            if (child.isDirectory) {
                deleteChildren(child)
            }
            child.delete()
        }
    }
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = 1024.0
    val mb = kb * 1024.0
    val gb = mb * 1024.0
    return when {
        bytes >= gb -> String.format("%.2f GB", bytes / gb)
        bytes >= mb -> String.format("%.1f MB", bytes / mb)
        bytes >= kb -> String.format("%.1f KB", bytes / kb)
        else -> "$bytes B"
    }
}
