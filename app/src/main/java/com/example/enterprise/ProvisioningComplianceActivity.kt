package com.example.enterprise

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.Intent
import android.os.Build
import android.os.Bundle

/**
 * Required Android Enterprise DPC compliance entry point on Android 12+ (API 31+).
 * Responds strictly to user-initiated OS provisioning callbacks.
 */
class ProvisioningComplianceActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        when (intent?.action) {
            DevicePolicyManager.ACTION_GET_PROVISIONING_MODE -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val resultIntent = Intent().apply {
                        putExtra(
                            DevicePolicyManager.EXTRA_PROVISIONING_MODE,
                            DevicePolicyManager.PROVISIONING_MODE_MANAGED_PROFILE
                        )
                    }
                    setResult(RESULT_OK, resultIntent)
                } else {
                    setResult(RESULT_CANCELED)
                }
            }

            DevicePolicyManager.ACTION_ADMIN_POLICY_COMPLIANCE -> {
                // Confirm baseline policy compliance; profile stays locally governed with user consent.
                setResult(RESULT_OK)
            }

            else -> {
                setResult(RESULT_CANCELED)
            }
        }

        finish()
    }
}
