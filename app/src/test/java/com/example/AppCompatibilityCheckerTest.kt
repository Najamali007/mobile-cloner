package com.example

import com.example.domain.compatibility.AppCompatibilityChecker
import com.example.domain.model.CompatibilityStatus
import com.example.domain.model.IsolationMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppCompatibilityCheckerTest {

    @Test
    fun whatsappBusiness_isRecommendedWithHonestLimits() {
        val report = AppCompatibilityChecker.evaluate("com.whatsapp.w4b")
        assertEquals(CompatibilityStatus.RECOMMENDED, report.status)
        assertTrue(report.supportedMethods.contains(IsolationMethod.WORK_PROFILE))
        assertTrue(report.supportedMethods.contains(IsolationMethod.SAMSUNG_SECURE_FOLDER))
        assertTrue(report.realisticLimitSummary.contains("up to 3", ignoreCase = true))
        assertTrue(report.securityCaveats.any { it.contains("phone number", ignoreCase = true) })
    }

    @Test
    fun telegram_reportsNativeMultiAccount() {
        val report = AppCompatibilityChecker.evaluate("org.telegram.messenger")
        assertEquals(CompatibilityStatus.MULTI_ACCOUNT_NATIVE, report.status)
        assertTrue(report.supportedMethods.contains(IsolationMethod.NATIVE_IN_APP_SWITCH))
    }

    @Test
    fun googleMessages_isMarkedUnsupported() {
        val report = AppCompatibilityChecker.evaluate("com.google.android.apps.messaging")
        assertEquals(CompatibilityStatus.UNSUPPORTED, report.status)
        assertEquals(listOf(IsolationMethod.PERSONAL_PROFILE), report.supportedMethods)
    }

    @Test
    fun unknownUserApp_requiresManualCheck() {
        val report = AppCompatibilityChecker.evaluate(
            packageName = "com.custom.vendor.crm",
            appName = "Vendor CRM",
            isInstalled = true,
            isSystemApp = false
        )
        assertEquals(CompatibilityStatus.MANUAL_CHECK, report.status)
        assertEquals("Vendor CRM", report.appName)
    }

    @Test
    fun unknownSystemApp_isNotRecommendedForCloning() {
        val report = AppCompatibilityChecker.evaluate(
            packageName = "com.android.systemui.helper",
            isSystemApp = true
        )
        assertEquals(CompatibilityStatus.UNSUPPORTED, report.status)
    }

    @Test
    fun packageFormatValidation_works() {
        assertTrue(AppCompatibilityChecker.isValidPackageFormat("com.whatsapp.w4b"))
        assertTrue(AppCompatibilityChecker.isValidPackageFormat("org.telegram.messenger"))
        assertFalse(AppCompatibilityChecker.isValidPackageFormat("whatsapp"))
        assertFalse(AppCompatibilityChecker.isValidPackageFormat("123.invalid"))
        assertFalse(AppCompatibilityChecker.isValidPackageFormat(""))
    }
}
