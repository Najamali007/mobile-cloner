package com.example.data.storage

import android.content.Context
import com.example.data.local.BusinessAccountEntity
import java.io.File

/**
 * Manages real per-slot private directories inside this app's internal storage:
 *   filesDir/slots/<slot_id>/slot_meta.json
 *
 * Strictly stores this app's own slot metadata (label, badge, target space).
 * Never claims to store or intercept third-party apps' encrypted chats/data.
 */
class SlotFolderManager(private val context: Context) {

    private val slotsRoot: File
        get() = File(context.filesDir, "slots").apply { if (!exists()) mkdirs() }

    fun ensureSlotFolder(account: BusinessAccountEntity): String {
        val safeName = "slot_${account.id}_${account.label.filter { it.isLetterOrDigit() }.lowercase()}"
        val folder = File(slotsRoot, safeName)
        if (!folder.exists()) {
            folder.mkdirs()
        }
        val metaFile = File(folder, "slot_meta.json")
        val json = """
            {
              "slotId": ${account.id},
              "label": "${escape(account.label)}",
              "appName": "${escape(account.appName)}",
              "packageName": "${escape(account.packageName)}",
              "isolationSpace": "${escape(account.isolationMethod)}",
              "badgeIcon": "${escape(account.badgeIcon)}",
              "badgeColor": "${escape(account.badgeColor)}",
              "updatedAt": ${account.updatedAt}
            }
        """.trimIndent()
        try {
            metaFile.writeText(json)
        } catch (_: Exception) {
            // Safe fallback if storage is temporarily tight
        }
        return folder.absolutePath
    }

    fun deleteSlotFolder(folderPath: String) {
        if (folderPath.isBlank()) return
        try {
            val folder = File(folderPath)
            if (folder.exists() && folder.canonicalPath.startsWith(slotsRoot.canonicalPath)) {
                folder.deleteRecursively()
            }
        } catch (_: Exception) {
            // Safely ignore
        }
    }

    fun clearAllSlotFolders() {
        try {
            slotsRoot.listFiles()?.forEach { it.deleteRecursively() }
        } catch (_: Exception) {
            // Safely ignore
        }
    }

    private fun escape(value: String): String =
        value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ")
}
