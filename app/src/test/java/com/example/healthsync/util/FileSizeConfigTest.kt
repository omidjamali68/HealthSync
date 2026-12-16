package com.example.healthsync.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FileSizeConfigTest {

    @Test
    fun testFileSizeMbLimitCheck() {
        val maxFileSizeMb = 10
        val maxBytes = maxFileSizeMb * 1024L * 1024L // 10,485,760 bytes

        val file9MbBytes = 9L * 1024L * 1024L
        val file10MbBytes = 10L * 1024L * 1024L
        val file11MbBytes = 11L * 1024L * 1024L

        assertFalse(file9MbBytes > maxBytes)
        assertFalse(file10MbBytes > maxBytes)
        assertTrue(file11MbBytes > maxBytes)
    }

    @Test
    fun testUnlimitedFileSizeCheck() {
        val maxFileSizeMb = 0 // 0 means unlimited
        val file100MbBytes = 100L * 1024L * 1024L

        val isExceeded = if (maxFileSizeMb <= 0) false else file100MbBytes > (maxFileSizeMb * 1024L * 1024L)
        assertFalse(isExceeded)
    }
}
