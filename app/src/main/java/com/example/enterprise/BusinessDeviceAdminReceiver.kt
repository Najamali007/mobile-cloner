package com.example.enterprise

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.MainActivity
import com.example.R

/**
 * Legitimate Android Enterprise DeviceAdminReceiver for managing a user-consented Work Profile.
 * Does not escalate privileges silently or bypass Android Enterprise enrollment dialogs.
 */
class BusinessDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        super.onProfileProvisioningComplete(context, intent)
        val manager = context.getSystemService(DevicePolicyManager::class.java) ?: return
        val componentName = getComponentName(context)

        try {
            manager.setProfileName(componentName, context.getString(R.string.device_admin_label))
            manager.setProfileEnabled(componentName)
        } catch (_: SecurityException) {
            // Only Profile Owner may modify profile metadata; safely ignore if invoked outside ownership.
            return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        context.startActivity(launchIntent)
    }

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Toast.makeText(
            context,
            "Business Work Profile admin component enabled.",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        return "Disabling this component stops Multi Business Cloner from managing Work Profile settings. Remove the Work Profile from Android Settings if you want all work apps wiped."
    }

    companion object {
        fun getComponentName(context: Context): ComponentName {
            return ComponentName(context.applicationContext, BusinessDeviceAdminReceiver::class.java)
        }
    }
}
