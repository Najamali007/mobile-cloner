package com.example.domain.compatibility

import com.example.domain.model.AppCategory
import com.example.domain.model.CompatibilityReport
import com.example.domain.model.CompatibilityStatus
import com.example.domain.model.IsolationMethod

/**
 * Pure Kotlin rule engine evaluating how supported business applications behave under
 * legitimate Android isolation boundaries (Work Profile, Samsung Secure Folder, Dual Messenger,
 * and native multi-account switching).
 *
 * Never promises unlimited clones or unofficial APK modification.
 */
object AppCompatibilityChecker {

    private data class KnownRule(
        val packageName: String,
        val defaultName: String,
        val category: AppCategory,
        val status: CompatibilityStatus,
        val methods: List<IsolationMethod>,
        val maxRealisticInstances: String,
        val notes: String,
        val caveats: List<String>
    )

    private val knownRules: Map<String, KnownRule> = listOf(
        KnownRule(
            packageName = "com.whatsapp.w4b",
            defaultName = "WhatsApp Business",
            category = AppCategory.MESSAGING,
            status = CompatibilityStatus.RECOMMENDED,
            methods = listOf(
                IsolationMethod.PERSONAL_PROFILE,
                IsolationMethod.WORK_PROFILE,
                IsolationMethod.SAMSUNG_SECURE_FOLDER
            ),
            maxRealisticInstances = "Typically up to 3 isolated instances on Galaxy (Personal + Work Profile + Secure Folder)",
            notes = "Each WhatsApp Business instance requires its own unique phone number and runs inside an official OS-isolated user profile. No APK modification is used.",
            caveats = listOf(
                "Requires a separate phone number per active WhatsApp Business registration.",
                "Unlimited accounts are not supported by Android profiles or WhatsApp Terms.",
                "Backups and chats remain completely sandboxed inside each profile."
            )
        ),
        KnownRule(
            packageName = "com.whatsapp",
            defaultName = "WhatsApp",
            category = AppCategory.MESSAGING,
            status = CompatibilityStatus.RECOMMENDED,
            methods = listOf(
                IsolationMethod.PERSONAL_PROFILE,
                IsolationMethod.WORK_PROFILE,
                IsolationMethod.SAMSUNG_SECURE_FOLDER,
                IsolationMethod.SAMSUNG_DUAL_MESSENGER,
                IsolationMethod.NATIVE_IN_APP_SWITCH
            ),
            maxRealisticInstances = "Up to 2 numbers in-app on supported versions, plus 1 instance per isolated OS profile",
            notes = "WhatsApp supports an official in-app second account switcher on many devices alongside Samsung Dual Messenger, Work Profile, and Secure Folder.",
            caveats = listOf(
                "Do not combine unofficial modded WhatsApp APKs—risk of permanent account suspension.",
                "Samsung Dual Messenger availability depends on One UI and carrier configuration."
            )
        ),
        KnownRule(
            packageName = "org.telegram.messenger",
            defaultName = "Telegram",
            category = AppCategory.MESSAGING,
            status = CompatibilityStatus.MULTI_ACCOUNT_NATIVE,
            methods = listOf(
                IsolationMethod.NATIVE_IN_APP_SWITCH,
                IsolationMethod.WORK_PROFILE,
                IsolationMethod.SAMSUNG_SECURE_FOLDER,
                IsolationMethod.SAMSUNG_DUAL_MESSENGER
            ),
            maxRealisticInstances = "Native support for multiple phone numbers inside the official app; extra separation via Work Profile",
            notes = "Prefer Telegram's built-in account switcher before creating an isolated OS profile unless strict data/notification separation is required.",
            caveats = listOf(
                "Built-in switching shares one app container; use Work Profile for strict storage separation."
            )
        ),
        KnownRule(
            packageName = "org.telegram.messenger.web",
            defaultName = "Telegram (Direct)",
            category = AppCategory.MESSAGING,
            status = CompatibilityStatus.MULTI_ACCOUNT_NATIVE,
            methods = listOf(
                IsolationMethod.NATIVE_IN_APP_SWITCH,
                IsolationMethod.WORK_PROFILE,
                IsolationMethod.SAMSUNG_SECURE_FOLDER
            ),
            maxRealisticInstances = "Native multi-account switcher plus OS profile isolation",
            notes = "Official direct distribution supports multi-account switching natively.",
            caveats = listOf(
                "Keep Telegram updated from official channels for security patches."
            )
        ),
        KnownRule(
            packageName = "com.slack",
            defaultName = "Slack",
            category = AppCategory.COMMUNICATION,
            status = CompatibilityStatus.MULTI_ACCOUNT_NATIVE,
            methods = listOf(
                IsolationMethod.NATIVE_IN_APP_SWITCH,
                IsolationMethod.WORK_PROFILE,
                IsolationMethod.SAMSUNG_SECURE_FOLDER
            ),
            maxRealisticInstances = "Multiple workspaces natively in-app; separate enterprise MDM sign-ins via Work Profile",
            notes = "Slack supports switching between many business workspaces natively. Use Work Profile if an employer requires managed policies.",
            caveats = listOf(
                "Enterprise workspaces with Intune or Knox policies may require Work Profile enrollment."
            )
        ),
        KnownRule(
            packageName = "com.microsoft.teams",
            defaultName = "Microsoft Teams",
            category = AppCategory.COMMUNICATION,
            status = CompatibilityStatus.MULTI_ACCOUNT_NATIVE,
            methods = listOf(
                IsolationMethod.NATIVE_IN_APP_SWITCH,
                IsolationMethod.WORK_PROFILE,
                IsolationMethod.SAMSUNG_SECURE_FOLDER
            ),
            maxRealisticInstances = "Multiple work/personal tenants supported in-app plus Work Profile isolation",
            notes = "Separate company tenants that enforce compliance policies work cleanest inside a dedicated Work Profile.",
            caveats = listOf(
                "Conditional Access policies may block access outside a compliant managed profile."
            )
        ),
        KnownRule(
            packageName = "com.google.android.gm",
            defaultName = "Gmail",
            category = AppCategory.EMAIL,
            status = CompatibilityStatus.MULTI_ACCOUNT_NATIVE,
            methods = listOf(
                IsolationMethod.NATIVE_IN_APP_SWITCH,
                IsolationMethod.WORK_PROFILE,
                IsolationMethod.SAMSUNG_SECURE_FOLDER
            ),
            maxRealisticInstances = "Multiple Google & IMAP accounts natively; separate corporate Workspace in Work Profile",
            notes = "Gmail supports multiple accounts directly. A Work Profile isolates business calendars, contacts, and Drive access.",
            caveats = listOf(
                "Google Workspace admins may restrict adding corporate accounts outside a Work Profile."
            )
        ),
        KnownRule(
            packageName = "com.microsoft.office.outlook",
            defaultName = "Microsoft Outlook",
            category = AppCategory.EMAIL,
            status = CompatibilityStatus.MULTI_ACCOUNT_NATIVE,
            methods = listOf(
                IsolationMethod.NATIVE_IN_APP_SWITCH,
                IsolationMethod.WORK_PROFILE,
                IsolationMethod.SAMSUNG_SECURE_FOLDER
            ),
            maxRealisticInstances = "Multiple Exchange/IMAP mailboxes in-app plus isolated Work Profile",
            notes = "Outlook supports unified multi-account management with optional OS profile isolation for strict notification separation.",
            caveats = listOf(
                "Intune App Protection Policies may limit sharing attachments between profiles."
            )
        ),
        KnownRule(
            packageName = "com.instagram.android",
            defaultName = "Instagram",
            category = AppCategory.SOCIAL_BUSINESS,
            status = CompatibilityStatus.MULTI_ACCOUNT_NATIVE,
            methods = listOf(
                IsolationMethod.NATIVE_IN_APP_SWITCH,
                IsolationMethod.WORK_PROFILE,
                IsolationMethod.SAMSUNG_SECURE_FOLDER
            ),
            maxRealisticInstances = "Up to 5 accounts natively in Instagram; extra separation via Work Profile or Secure Folder",
            notes = "Instagram supports native multi-account switching. Use OS isolation to keep brand media galleries and notifications distinct.",
            caveats = listOf(
                "Rapid logins across many devices may trigger automated security verification."
            )
        ),
        KnownRule(
            packageName = "com.facebook.pages.app",
            defaultName = "Meta Business Suite",
            category = AppCategory.SOCIAL_BUSINESS,
            status = CompatibilityStatus.RECOMMENDED,
            methods = listOf(
                IsolationMethod.NATIVE_IN_APP_SWITCH,
                IsolationMethod.WORK_PROFILE,
                IsolationMethod.SAMSUNG_SECURE_FOLDER
            ),
            maxRealisticInstances = "Multiple Pages managed in-app; 1 extra isolated login per OS profile",
            notes = "Works reliably inside Android Work Profile and Samsung Secure Folder for separating agency and client Meta logins.",
            caveats = listOf(
                "Two-factor authentication codes remain bound to each Meta account."
            )
        ),
        KnownRule(
            packageName = "com.facebook.orca",
            defaultName = "Messenger",
            category = AppCategory.MESSAGING,
            status = CompatibilityStatus.SUPPORTED_LIMITED,
            methods = listOf(
                IsolationMethod.NATIVE_IN_APP_SWITCH,
                IsolationMethod.SAMSUNG_DUAL_MESSENGER,
                IsolationMethod.WORK_PROFILE,
                IsolationMethod.SAMSUNG_SECURE_FOLDER
            ),
            maxRealisticInstances = "Limited by OS profile count; check Samsung Dual Messenger compatibility",
            notes = "Messenger works in Work Profile and Secure Folder; Dual Messenger availability varies by One UI build.",
            caveats = listOf(
                "Encrypted chat backups depend on the account linked in each profile."
            )
        ),
        KnownRule(
            packageName = "com.linkedin.android",
            defaultName = "LinkedIn",
            category = AppCategory.SOCIAL_BUSINESS,
            status = CompatibilityStatus.SUPPORTED_LIMITED,
            methods = listOf(
                IsolationMethod.WORK_PROFILE,
                IsolationMethod.SAMSUNG_SECURE_FOLDER
            ),
            maxRealisticInstances = "1 login per OS profile",
            notes = "Use Work Profile or Samsung Secure Folder only for distinct authorized business/client identities.",
            caveats = listOf(
                "Follow LinkedIn Terms of Service regarding one primary identity per person."
            )
        ),
        KnownRule(
            packageName = "org.thoughtcrime.securesms",
            defaultName = "Signal",
            category = AppCategory.MESSAGING,
            status = CompatibilityStatus.RECOMMENDED,
            methods = listOf(
                IsolationMethod.PERSONAL_PROFILE,
                IsolationMethod.WORK_PROFILE,
                IsolationMethod.SAMSUNG_SECURE_FOLDER
            ),
            maxRealisticInstances = "1 registration per isolated OS profile (unique phone number required)",
            notes = "Runs cleanly inside isolated Android profiles with independent encryption keys.",
            caveats = listOf(
                "Each Signal instance requires a distinct phone number for registration."
            )
        ),
        KnownRule(
            packageName = "com.viber.voip",
            defaultName = "Viber",
            category = AppCategory.MESSAGING,
            status = CompatibilityStatus.SUPPORTED_LIMITED,
            methods = listOf(
                IsolationMethod.SAMSUNG_DUAL_MESSENGER,
                IsolationMethod.WORK_PROFILE,
                IsolationMethod.SAMSUNG_SECURE_FOLDER
            ),
            maxRealisticInstances = "1 phone number per isolated profile or Dual Messenger slot",
            notes = "Requires independent phone number verification inside each isolated profile.",
            caveats = listOf(
                "Backup sync requires separate cloud account mapping per instance."
            )
        ),
        KnownRule(
            packageName = "us.zoom.videomeetings",
            defaultName = "Zoom",
            category = AppCategory.COMMUNICATION,
            status = CompatibilityStatus.RECOMMENDED,
            methods = listOf(
                IsolationMethod.WORK_PROFILE,
                IsolationMethod.SAMSUNG_SECURE_FOLDER
            ),
            maxRealisticInstances = "1 active tenant login per isolated OS profile",
            notes = "Cleanly separates employer SSO meetings from personal or consulting accounts.",
            caveats = listOf(
                "Calendar integration stays scoped to the profile where Zoom is installed."
            )
        ),
        KnownRule(
            packageName = "com.google.android.apps.messaging",
            defaultName = "Google Messages",
            category = AppCategory.MESSAGING,
            status = CompatibilityStatus.UNSUPPORTED,
            methods = listOf(IsolationMethod.PERSONAL_PROFILE),
            maxRealisticInstances = "Personal profile only (system SMS role)",
            notes = "System SMS/RCS apps typically bind to the primary user profile and SIM stack; cloning is generally not supported by Android.",
            caveats = listOf(
                "Use dual-SIM selection inside the primary messaging app instead of cloning."
            )
        )
    ).associateBy { it.packageName }

    fun featuredBusinessPackages(): List<String> = knownRules.keys.toList()

    fun isKnownBusinessPackage(packageName: String): Boolean = knownRules.containsKey(packageName)

    fun evaluate(
        packageName: String,
        appName: String? = null,
        isInstalled: Boolean = true,
        isSystemApp: Boolean = false
    ): CompatibilityReport {
        val cleanPkg = packageName.trim().lowercase()
        val rule = knownRules[cleanPkg]
        if (rule != null) {
            return CompatibilityReport(
                packageName = rule.packageName,
                appName = appName?.takeIf { it.isNotBlank() } ?: rule.defaultName,
                isInstalled = isInstalled,
                status = rule.status,
                category = rule.category,
                supportedMethods = rule.methods,
                realisticLimitSummary = rule.maxRealisticInstances,
                technicalNotes = rule.notes,
                securityCaveats = rule.caveats
            )
        }

        val resolvedName = appName?.takeIf { it.isNotBlank() }
            ?: cleanPkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }.ifBlank { "Unknown App" }

        if (isSystemApp) {
            return CompatibilityReport(
                packageName = cleanPkg,
                appName = resolvedName,
                isInstalled = isInstalled,
                status = CompatibilityStatus.UNSUPPORTED,
                category = AppCategory.OTHER,
                supportedMethods = listOf(IsolationMethod.PERSONAL_PROFILE),
                realisticLimitSummary = "System package — generally not eligible for Work Profile duplication",
                technicalNotes = "Pre-installed hardware, carrier, and telephony components are bound to the primary Android user profile.",
                securityCaveats = listOf(
                    "Do not attempt to force-install or repackage system APKs.",
                    "Use official OS settings if dual-SIM or multi-user access is needed."
                )
            )
        }

        return CompatibilityReport(
            packageName = cleanPkg,
            appName = resolvedName,
            isInstalled = isInstalled,
            status = CompatibilityStatus.MANUAL_CHECK,
            category = AppCategory.OTHER,
            supportedMethods = listOf(
                IsolationMethod.WORK_PROFILE,
                IsolationMethod.SAMSUNG_SECURE_FOLDER
            ),
            realisticLimitSummary = "At most 1 separate instance per supported OS profile (Work Profile / Secure Folder)",
            technicalNotes = "This package is not on the verified business rule list. Many standard Play Store apps run cleanly in an Android Work Profile or Samsung Secure Folder, but Play Integrity checks, banking rules, or hardware bindings may restrict isolation.",
            securityCaveats = listOf(
                "Install the official app from Google Play inside the Work Profile or Secure Folder.",
                "Multi Business Cloner never modifies APK signatures or bypasses app security checks.",
                "Banking, government, and authentication apps may prohibit secondary profiles."
            )
        )
    }

    fun evaluateInstalledMetadata(
        packageName: String,
        appName: String,
        isSystemApp: Boolean
    ): Triple<AppCategory, CompatibilityStatus, List<IsolationMethod>> {
        val report = evaluate(
            packageName = packageName,
            appName = appName,
            isInstalled = true,
            isSystemApp = isSystemApp
        )
        return Triple(report.category, report.status, report.supportedMethods)
    }

    fun isValidPackageFormat(input: String): Boolean {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return false
        val regex = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
        return regex.matches(trimmed)
    }
}
