package com.ulgentube.app

import com.ulgentube.app.engine.AppUpdateManager
import com.ulgentube.app.ui.components.PinHashUtil
import com.ulgentube.app.util.DiagnosticLogManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.MessageDigest

class SecurityFixesTest {

    @Test
    fun pinHashUtil_supportsPbkdf2AndLegacySha256BackwardsCompatibility() {
        val pbkdf2Hash = PinHashUtil.hashPin("1357")
        assertTrue(pbkdf2Hash.startsWith("pbkdf2:"))
        assertTrue(PinHashUtil.verifyPin("1357", pbkdf2Hash))
        assertFalse(PinHashUtil.verifyPin("0000", pbkdf2Hash))

        val legacySalt = "0123456789abcdef"
        val legacyHex = MessageDigest.getInstance("SHA-256")
            .digest("$legacySalt:2468".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        val legacyStored = "$legacySalt:$legacyHex"

        assertTrue(PinHashUtil.verifyPin("2468", legacyStored))
        assertFalse(PinHashUtil.verifyPin("9999", legacyStored))
    }

    @Test
    fun appUpdateManager_enforcesHttpsAndGitHubDomains() {
        assertTrue(AppUpdateManager.isAllowedGitHubDownloadUrl("https://github.com/ulgenzade/UlgenTube/releases/download/v2.3.3/app.apk"))
        assertTrue(AppUpdateManager.isAllowedGitHubDownloadUrl("https://objects.githubusercontent.com/github-production-release-asset/app.apk"))
        assertTrue(AppUpdateManager.isAllowedGitHubDownloadUrl("https://release-assets.githubusercontent.com/asset/app.apk"))

        assertFalse(AppUpdateManager.isAllowedGitHubDownloadUrl("http://github.com/ulgenzade/UlgenTube/app.apk"))
        assertFalse(AppUpdateManager.isAllowedGitHubDownloadUrl("https://evil.com/app.apk"))
        assertFalse(AppUpdateManager.isAllowedGitHubDownloadUrl("https://127.0.0.1/app.apk"))
        assertFalse(AppUpdateManager.isAllowedGitHubDownloadUrl("https://github.com.evil.com/app.apk"))
    }

    @Test
    fun diagnosticLogManager_masksExtraTokensCookiesAndLocalPaths() {
        val raw = "cookie: auth_token=secret123; SID=abcXYZ; access_token=tok999 file=/data/user/0/com.ulgentube.app/files/secret.mp4 and /storage/emulated/0/Download/vid.mp4"
        val sanitized = DiagnosticLogManager.sanitizeSensitive(raw)

        assertFalse(sanitized.contains("secret123"))
        assertFalse(sanitized.contains("abcXYZ"))
        assertFalse(sanitized.contains("tok999"))
        assertFalse(sanitized.contains("/data/user/0"))
        assertFalse(sanitized.contains("/storage/emulated/0"))
        assertTrue(sanitized.contains("auth_token=***"))
        assertTrue(sanitized.contains("SID=***"))
        assertTrue(sanitized.contains("access_token=***"))
        assertTrue(sanitized.contains("[yol]"))
    }
}
