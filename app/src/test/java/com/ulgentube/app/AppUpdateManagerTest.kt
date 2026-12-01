package com.ulgentube.app

import com.ulgentube.app.engine.AppUpdateManager
import com.ulgentube.app.engine.ReleaseAsset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateManagerTest {

    @Test
    fun isNewerVersion_handlesSemanticComparisonsAccurately() {
        assertTrue(AppUpdateManager.isNewerVersion("v2.2.2", "2.2.1"))
        assertTrue(AppUpdateManager.isNewerVersion("2.3.0", "2.2.9"))
        assertTrue(AppUpdateManager.isNewerVersion("v3.0.0", "2.9.9"))
        assertTrue(AppUpdateManager.isNewerVersion("2.2.1.1", "2.2.1"))

        assertFalse(AppUpdateManager.isNewerVersion("v2.2.1", "2.2.1"))
        assertFalse(AppUpdateManager.isNewerVersion("2.2.0", "2.2.1"))
        assertFalse(AppUpdateManager.isNewerVersion("1.9.9", "2.0.0"))
        assertFalse(AppUpdateManager.isNewerVersion("", "2.2.1"))
    }

    @Test
    fun pickBestApkAsset_prefersExactAbiThenUniversalFallback() {
        val arm64 = ReleaseAsset("UlgenTube-v2.2.2-arm64-v8a.apk", "https://example.com/arm64.apk", 75_000_000L)
        val armv7 = ReleaseAsset("UlgenTube-v2.2.2-armeabi-v7a.apk", "https://example.com/armv7.apk", 68_000_000L)
        val universal = ReleaseAsset("UlgenTube-v2.2.2-universal.apk", "https://example.com/uni.apk", 230_000_000L)
        val nonApk = ReleaseAsset("checksums.txt", "https://example.com/checksums.txt", 128L)

        val assets = listOf(nonApk, armv7, arm64, universal)

        assertEquals(arm64, AppUpdateManager.pickBestApkAsset(assets, listOf("arm64-v8a", "armeabi-v7a")))
        assertEquals(armv7, AppUpdateManager.pickBestApkAsset(assets, listOf("armeabi-v7a")))
        assertEquals(universal, AppUpdateManager.pickBestApkAsset(assets, listOf("riscv64")))
        assertNull(AppUpdateManager.pickBestApkAsset(listOf(nonApk), listOf("arm64-v8a")))
    }
}
