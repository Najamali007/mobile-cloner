package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Local-only notification log captured strictly with explicit user-granted Notification Access.
 * Never uploaded to any server; capped locally for speed and minimal storage.
 */
@Entity(
    tableName = "captured_notifications",
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["packageName"])
    ]
)
data class AppNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val notificationKey: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isWorkProfile: Boolean = false,
    val isRead: Boolean = false
)
