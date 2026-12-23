package com.example

import com.example.data.storage.formatBytes
import org.junit.Assert.assertEquals
import org.junit.Test

class StorageFormatTest {

    @Test
    fun formatBytes_handlesUnitsAccurately() {
        assertEquals("0 B", formatBytes(0L))
        assertEquals("512 B", formatBytes(512L))
        assertEquals("1.0 KB", formatBytes(1024L))
        assertEquals("1.0 MB", formatBytes(1024L * 1024L))
        assertEquals("2.00 GB", formatBytes(2L * 1024L * 1024L * 1024L))
    }
}
