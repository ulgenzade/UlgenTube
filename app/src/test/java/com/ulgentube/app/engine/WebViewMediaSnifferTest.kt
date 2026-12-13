package com.ulgentube.app.engine

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebViewMediaSnifferTest {

    @Test
    fun isBlockedOrChallengeUrl_detectsLoginChallengeCheckpointAndSuspended() {
        assertTrue(WebViewMediaSniffer.isBlockedOrChallengeUrl("https://www.instagram.com/accounts/login/?next=/reel/abc/"))
        assertTrue(WebViewMediaSniffer.isBlockedOrChallengeUrl("https://www.instagram.com/challenge/"))
        assertTrue(WebViewMediaSniffer.isBlockedOrChallengeUrl("https://www.instagram.com/checkpoint/"))
        assertTrue(WebViewMediaSniffer.isBlockedOrChallengeUrl("https://www.instagram.com/accounts/suspended/"))
        assertTrue(WebViewMediaSniffer.isBlockedOrChallengeUrl("https://www.instagram.com/consent/"))
    }

    @Test
    fun isBlockedOrChallengeUrl_allowsNormalReelAndPostUrls() {
        assertFalse(WebViewMediaSniffer.isBlockedOrChallengeUrl("https://www.instagram.com/reel/Dgu8_mzigXW/"))
        assertFalse(WebViewMediaSniffer.isBlockedOrChallengeUrl("https://www.instagram.com/p/Dgu8_mzigXW/embed/captioned/"))
        assertFalse(WebViewMediaSniffer.isBlockedOrChallengeUrl(null))
        assertFalse(WebViewMediaSniffer.isBlockedOrChallengeUrl(""))
    }
}
