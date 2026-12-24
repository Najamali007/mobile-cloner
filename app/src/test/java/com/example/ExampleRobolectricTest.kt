package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.BusinessAccountEntity
import com.example.data.repository.AccountRepository
import com.example.enterprise.WorkProfileManager
import com.example.samsung.SamsungEnvironmentDetector
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase
    private lateinit var repository: AccountRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = AccountRepository(database.businessAccountDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun appName_matchesBranding() {
        assertEquals("Multi Business Cloner", context.getString(R.string.app_name))
    }

    @Test
    fun roomRepository_insertsUpdatesAndDeletesAccounts() = runTest {
        val insertedId = repository.addAccount(
            BusinessAccountEntity(
                label = "Sales WhatsApp",
                appName = "WhatsApp Business",
                packageName = "com.whatsapp.w4b",
                isolationMethod = "WORK_PROFILE",
                status = "PLANNED",
                businessRole = "Retail Sales"
            )
        )
        assertTrue(insertedId > 0L)

        val listAfterInsert = repository.allAccounts.first()
        assertEquals(1, listAfterInsert.size)
        assertEquals("Sales WhatsApp", listAfterInsert.first().label)

        repository.updateAccount(
            listAfterInsert.first().copy(status = "ACTIVE", notes = "Ready in Work tab")
        )
        val updated = repository.allAccounts.first().first()
        assertEquals("ACTIVE", updated.status)
        assertEquals("Ready in Work tab", updated.notes)

        repository.deleteAccount(updated)
        assertTrue(repository.allAccounts.first().isEmpty())
    }

    @Test
    fun workProfileManager_reportsNonOwnerAndRefusesFakeWipe() {
        val manager = WorkProfileManager(context)
        val status = manager.readProfileStatus()
        assertFalse(status.isAppProfileOwner)
        assertTrue(status.activeUserProfileCount >= 1)

        val wipeResult = manager.removeManagedProfileIfOwner()
        assertTrue("Expected failure when not Profile Owner", wipeResult.isFailure)
    }

    @Test
    fun samsungDetector_returnsSafeDefaultInfo() {
        val info = SamsungEnvironmentDetector.detect(context)
        assertTrue(info.manufacturer.isNotBlank())
        assertTrue(info.availabilitySummary.isNotBlank())
    }

    @Test
    fun notificationDao_tracksUnreadMarksReadAndClears() = runTest {
        val dao = database.appNotificationDao()
        val id1 = dao.insert(
            com.example.data.local.AppNotificationEntity(
                notificationKey = "k1",
                packageName = "com.whatsapp.w4b",
                appName = "WhatsApp Business",
                title = "Client A",
                content = "Order confirmed",
                isWorkProfile = true,
                isRead = false
            )
        )
        dao.insert(
            com.example.data.local.AppNotificationEntity(
                notificationKey = "k2",
                packageName = "org.telegram.messenger",
                appName = "Telegram",
                title = "Team Chat",
                content = "Updated schedule",
                isWorkProfile = false,
                isRead = false
            )
        )

        assertEquals(2, dao.observeUnreadCount().first())
        dao.markRead(id1)
        assertEquals(1, dao.observeUnreadCount().first())
        dao.markAllRead()
        assertEquals(0, dao.observeUnreadCount().first())
        dao.clearAll()
        assertTrue(dao.observeRecent().first().isEmpty())
    }

    @Test
    fun notificationListener_defaultsToDisabledInTestEnvironment() {
        val enabled = com.example.notifications.BusinessNotificationListenerService
            .isNotificationAccessEnabled(context)
        assertFalse(enabled)
    }

    @Test
    fun slotFolderManager_createsMetadataAndDeletesCleanly() {
        val manager = com.example.data.storage.SlotFolderManager(context)
        val account = BusinessAccountEntity(
            id = 42L,
            label = "WA2",
            appName = "WhatsApp Business",
            packageName = "com.whatsapp.w4b",
            isolationMethod = "WORK_PROFILE",
            status = "ACTIVE",
            badgeIcon = "STORE",
            badgeColor = "EMERALD"
        )
        val folderPath = manager.ensureSlotFolder(account)
        val folder = java.io.File(folderPath)
        val metaFile = java.io.File(folder, "slot_meta.json")
        assertTrue(folder.exists())
        assertTrue(metaFile.exists())
        val content = metaFile.readText()
        assertTrue(content.contains("\"label\": \"WA2\""))
        assertTrue(content.contains("\"badgeIcon\": \"STORE\""))

        manager.deleteSlotFolder(folderPath)
        assertFalse(folder.exists())
    }

    @Test
    fun roomRepository_persistsBadgeAndFolderFields() = runTest {
        val id = repository.addAccount(
            BusinessAccountEntity(
                label = "Shop1",
                appName = "WhatsApp Business",
                packageName = "com.whatsapp.w4b",
                isolationMethod = "SAMSUNG_SECURE_FOLDER",
                status = "ACTIVE",
                badgeIcon = "CROWN",
                badgeColor = "VIOLET",
                slotFolderPath = "/data/user/0/app/files/slots/slot_1_shop1"
            )
        )
        val saved = repository.allAccounts.first().first { it.id == id }
        assertEquals("Shop1", saved.label)
        assertEquals("CROWN", saved.badgeIcon)
        assertEquals("VIOLET", saved.badgeColor)
        assertEquals("/data/user/0/app/files/slots/slot_1_shop1", saved.slotFolderPath)
    }
}
