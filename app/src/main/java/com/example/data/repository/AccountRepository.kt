package com.example.data.repository

import com.example.data.local.BusinessAccountDao
import com.example.data.local.BusinessAccountEntity
import kotlinx.coroutines.flow.Flow

class AccountRepository(private val dao: BusinessAccountDao) {
    val allAccounts: Flow<List<BusinessAccountEntity>> = dao.observeAllAccounts()
    val accountCount: Flow<Int> = dao.observeAccountCount()

    suspend fun addAccount(account: BusinessAccountEntity): Long {
        val now = System.currentTimeMillis()
        return dao.insertAccount(
            account.copy(
                label = account.label.trim(),
                appName = account.appName.trim(),
                packageName = account.packageName.trim(),
                businessRole = account.businessRole.trim(),
                notes = account.notes.trim(),
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateAccount(account: BusinessAccountEntity) {
        dao.updateAccount(
            account.copy(
                label = account.label.trim(),
                appName = account.appName.trim(),
                packageName = account.packageName.trim(),
                businessRole = account.businessRole.trim(),
                notes = account.notes.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteAccount(account: BusinessAccountEntity) {
        dao.deleteAccount(account)
    }

    suspend fun clearAllAccounts() {
        dao.clearAll()
    }
}
