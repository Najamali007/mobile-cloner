package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local-only metadata record for a user-organized business account.
 * Intentionally stores NO passwords, OTP codes, private messages, or contacts.
 */
@Entity(tableName = "business_accounts")
data class BusinessAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val appName: String,
    val packageName: String,
    val isolationMethod: String,
    val status: String,
    val businessRole: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
