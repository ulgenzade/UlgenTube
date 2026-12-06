package com.ulgentube.app.engine

import com.ulgentube.app.domain.model.PlatformType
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

    @Test
    fun instagramAuthCookies_requireSessionIdOrDsUserIdAndIgnoreAnonymousOrOtherPlatforms() {
        val youtubeOnly = """
            # Netscape HTTP Cookie File
            .youtube.com	TRUE	/	TRUE	$futureEpoch	LOGIN_INFO	yt_token
        """.trimIndent()
        val anonymousInstagram = """
            # Netscape HTTP Cookie File
            .instagram.com	TRUE	/	TRUE	$futureEpoch	csrftoken	csrf_val
            .instagram.com	TRUE	/	TRUE	$futureEpoch	mid	mid_val
        """.trimIndent()
        val authenticatedInstagram = """
            # Netscape HTTP Cookie File
            #HttpOnly_.instagram.com	TRUE	/	TRUE	$futureEpoch	sessionid	ig_session
        """.trimIndent()
        val expiredInstagram = """
            # Netscape HTTP Cookie File
            .instagram.com	TRUE	/	TRUE	$pastEpoch	sessionid	expired_ig_session
        """.trimIndent()

        assertFalse(CookieRepository.hasCookiesForPlatform(youtubeOnly, PlatformType.INSTAGRAM, nowEpochSeconds = nowEpoch))
        assertFalse(CookieRepository.hasInstagramAuthCookies(youtubeOnly, nowEpochSeconds = nowEpoch))

        assertTrue(CookieRepository.hasCookiesForPlatform(anonymousInstagram, PlatformType.INSTAGRAM, nowEpochSeconds = nowEpoch))
        assertFalse(CookieRepository.hasInstagramAuthCookies(anonymousInstagram, nowEpochSeconds = nowEpoch))

        assertTrue(CookieRepository.hasInstagramAuthCookies(authenticatedInstagram, nowEpochSeconds = nowEpoch))
        assertFalse(CookieRepository.hasInstagramAuthCookies(expiredInstagram, nowEpochSeconds = nowEpoch))
    }

    @Test
    fun platformCookieIsolation_isolatesEachPlatformDomain() {
        val mixedSocialContent = """
            # Netscape HTTP Cookie File
            .reddit.com	TRUE	/	TRUE	$futureEpoch	reddit_session	r_sess
            .tiktok.com	TRUE	/	TRUE	$futureEpoch	sessionid	tt_sess
            .x.com	TRUE	/	TRUE	$futureEpoch	auth_token	x_auth
        """.trimIndent()

        assertTrue(CookieRepository.hasCookiesForPlatform(mixedSocialContent, PlatformType.REDDIT, nowEpochSeconds = nowEpoch))
        assertTrue(CookieRepository.hasCookiesForPlatform(mixedSocialContent, PlatformType.TIKTOK, nowEpochSeconds = nowEpoch))
        assertTrue(CookieRepository.hasCookiesForPlatform(mixedSocialContent, PlatformType.TWITTER_X, nowEpochSeconds = nowEpoch))

        assertFalse(CookieRepository.hasCookiesForPlatform(mixedSocialContent, PlatformType.INSTAGRAM, nowEpochSeconds = nowEpoch))
        assertFalse(CookieRepository.hasCookiesForPlatform(mixedSocialContent, PlatformType.YOUTUBE, nowEpochSeconds = nowEpoch))
        assertTrue(CookieRepository.hasCookiesForPlatform(mixedSocialContent, PlatformType.OTHER, nowEpochSeconds = nowEpoch))

        val twitterDomainOnly = """
            # Netscape HTTP Cookie File
            .twitter.com	TRUE	/	TRUE	$futureEpoch	auth_token	tw_auth
        """.trimIndent()
        assertTrue(CookieRepository.hasCookiesForPlatform(twitterDomainOnly, PlatformType.TWITTER_X, nowEpochSeconds = nowEpoch))
        assertFalse(CookieRepository.hasCookiesForPlatform(twitterDomainOnly, PlatformType.REDDIT, nowEpochSeconds = nowEpoch))
    }
}
