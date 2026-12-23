package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppNotificationDao {
    @Query("SELECT * FROM captured_notifications ORDER BY timestamp DESC LIMIT 200")
    fun observeRecent(): Flow<List<AppNotificationEntity>>

    @Query("SELECT COUNT(*) FROM captured_notifications WHERE isRead = 0")
    fun observeUnreadCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AppNotificationEntity): Long

    @Query("UPDATE captured_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: Long)

    @Query("UPDATE captured_notifications SET isRead = 1 WHERE isRead = 0")
    suspend fun markAllRead()

    @Query("DELETE FROM captured_notifications WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM captured_notifications")
    suspend fun clearAll()

    @Query(
        "DELETE FROM captured_notifications WHERE id NOT IN " +
            "(SELECT id FROM captured_notifications ORDER BY timestamp DESC LIMIT :keepCount)"
    )
    suspend fun trimToLatest(keepCount: Int = 200)
}
