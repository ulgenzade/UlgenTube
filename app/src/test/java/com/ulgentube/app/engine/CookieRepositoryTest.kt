package com.ulgentube.app.engine

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CookieRepositoryTest {

    private val nowEpoch = 1_800_000_000L
    private val futureEpoch = 1_900_000_000L
    private val pastEpoch = 1_700_000_000L

    @Test
    fun instagramOnlyCookies_doNotMatchYouTubeOrAuth() {
        val content = """
            # Netscape HTTP Cookie File
            .instagram.com	TRUE	/	TRUE	$futureEpoch	sessionid	abc123session
            .instagram.com	TRUE	/	TRUE	$futureEpoch	ds_user_id	987654321
        """.trimIndent()

        assertTrue(CookieRepository.hasCookiesForDomain(content, "instagram.com", nowEpochSeconds = nowEpoch))
        assertFalse(CookieRepository.hasCookiesForDomain(content, "youtube.com", "google.com", nowEpochSeconds = nowEpoch))
        assertFalse(CookieRepository.hasYouTubeAuthCookies(content, nowEpochSeconds = nowEpoch))
    }

    @Test
    fun anonymousYouTubeCookies_matchDomainButNotAuth() {
        val content = """
            # Netscape HTTP Cookie File
            .youtube.com	TRUE	/	TRUE	$futureEpoch	VISITOR_INFO1_LIVE	visitor_token
            .youtube.com	TRUE	/	TRUE	$futureEpoch	CONSENT	YES+cb
            .youtube.com	TRUE	/	TRUE	$futureEpoch	YSC	ysc_val
        """.trimIndent()

        assertTrue(CookieRepository.hasCookiesForDomain(content, "youtube.com", nowEpochSeconds = nowEpoch))
        assertFalse(CookieRepository.hasYouTubeAuthCookies(content, nowEpochSeconds = nowEpoch))
    }

    @Test
    fun authenticatedYouTubeAndGoogleCookies_areDetectedIncludingHttpOnly() {
        val ytLoginContent = """
            # Netscape HTTP Cookie File
            #HttpOnly_.youtube.com	TRUE	/	TRUE	$futureEpoch	LOGIN_INFO	secret_login_token
        """.trimIndent()

        val googleSapisidContent = """
            # Netscape HTTP Cookie File
            .google.com	TRUE	/	TRUE	$futureEpoch	__Secure-3PSID	secret_psid_value
        """.trimIndent()

        assertTrue(CookieRepository.hasYouTubeAuthCookies(ytLoginContent, nowEpochSeconds = nowEpoch))
        assertTrue(CookieRepository.hasYouTubeAuthCookies(googleSapisidContent, nowEpochSeconds = nowEpoch))
    }

    @Test
    fun expiredAuthCookie_isIgnoredAndSessionCookieIsValid() {
        val expiredContent = """
            # Netscape HTTP Cookie File
            .youtube.com	TRUE	/	TRUE	$pastEpoch	LOGIN_INFO	expired_token
            .google.com	TRUE	/	TRUE	$pastEpoch	SAPISID	expired_sapisid
        """.trimIndent()

        val sessionContent = """
            # Netscape HTTP Cookie File
            .youtube.com	TRUE	/	TRUE	0	LOGIN_INFO	session_token
        """.trimIndent()

        assertFalse(CookieRepository.hasYouTubeAuthCookies(expiredContent, nowEpochSeconds = nowEpoch))
        assertTrue(CookieRepository.hasYouTubeAuthCookies(sessionContent, nowEpochSeconds = nowEpoch))
    }
}
