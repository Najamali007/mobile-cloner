package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BusinessAccountDao {
    @Query("SELECT * FROM business_accounts ORDER BY updatedAt DESC")
    fun observeAllAccounts(): Flow<List<BusinessAccountEntity>>

    @Query("SELECT COUNT(*) FROM business_accounts")
    fun observeAccountCount(): Flow<Int>

    @Query("SELECT * FROM business_accounts WHERE id = :id LIMIT 1")
    suspend fun getAccountById(id: Long): BusinessAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: BusinessAccountEntity): Long

    @Update
    suspend fun updateAccount(account: BusinessAccountEntity)

    @Delete
    suspend fun deleteAccount(account: BusinessAccountEntity)

    @Query("DELETE FROM business_accounts WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM business_accounts")
    suspend fun clearAll()
}
