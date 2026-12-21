package com.ulgentube.app

import com.ulgentube.app.engine.SocialImageExtractor
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SocialImageExtractorInstagramTest {

    private val extractor = SocialImageExtractor(okHttpClient = OkHttpClient())

    @Test
    fun canonicalMediaKey_deduplicatesSameMediaWithDifferentTokenQueryParams() {
        val urlA = "https://scontent-ist1-1.cdninstagram.com/v/t51.2885-15/456789123_111_n.mp4?efg=aaa&ig_cache_key=MzQxMjM0NTY3ODkwMTIzNA%3D%3D.3-ccb7-5&oh=token1&oe=AAA"
        val urlB = "https://scontent-iad3-2.cdninstagram.com/v/t51.2885-15/987654321_222_n.mp4?efg=bbb&ig_cache_key=MzQxMjM0NTY3ODkwMTIzNA==.3-ccb7-5&oh=token2&oe=BBB"
        val urlOther = "https://scontent-ist1-1.cdninstagram.com/v/t51.2885-15/456789123_111_n.mp4?ig_cache_key=OTk5OTk5.3-ccb7-5"

        val keyA = extractor.canonicalMediaKey(urlA)
        val keyB = extractor.canonicalMediaKey(urlB)
        val keyOther = extractor.canonicalMediaKey(urlOther)

        assertEquals(keyA, keyB)
        assertNotEquals(keyA, keyOther)
    }

    @Test
    fun canonicalMediaKey_fallsBackToFilenameWhenNoCacheKey() {
        val url1 = "https://video.fbcdn.net/v/t50.2886-16/media_file_123_n.mp4?oe=111&oh=aaa"
        val url2 = "https://video-amt2-1.xx.fbcdn.net/v/t50.2886-16/media_file_123_n.mp4?oe=222&oh=bbb"

        assertEquals("media_file_123_n.mp4", extractor.canonicalMediaKey(url1))
        assertEquals(extractor.canonicalMediaKey(url1), extractor.canonicalMediaKey(url2))
    }

    @Test
    fun isGenericInstagramTitle_filtersProxyAndGenericPlaceholders() {
        assertTrue(extractor.isGenericInstagramTitle(null))
        assertTrue(extractor.isGenericInstagramTitle("   "))
        assertTrue(extractor.isGenericInstagramTitle("Instagram"))
        assertTrue(extractor.isGenericInstagramTitle("vxinstagram"))
        assertTrue(extractor.isGenericInstagramTitle("eeinstagram"))
        assertTrue(extractor.isGenericInstagramTitle("Instagram Gönderisi"))
        assertTrue(extractor.isGenericInstagramTitle("Log in • Instagram"))

        assertFalse(extractor.isGenericInstagramTitle("CAMPEONES DEL MUNDO"))
    }

    @Test
    fun parseInstagramTitleAndAuthor_extractsRealCaptionAndAuthorFromMeta() {
        val ogTitle = "Leo Messi on Instagram: \"CAMPEONES DEL MUNDO!!!!!!!\""
        val ogDesc = "74M likes, 2M comments - leomessi on December 18, 2022: \"CAMPEONES DEL MUNDO!!!!!!!\""

        val (title, author) = extractor.parseInstagramTitleAndAuthor(ogTitle, ogDesc)
        assertEquals("CAMPEONES DEL MUNDO!!!!!!!", title)
        assertEquals("Leo Messi", author)

        val (onlyDescTitle, onlyDescAuthor) = extractor.parseInstagramTitleAndAuthor(
            rawOgTitle = "vxinstagram",
            rawOgDescription = "12K likes, 45 comments - ulgendev on November 20, 2026: \"Yeni uygulama testi\""
        )
        assertEquals("Yeni uygulama testi", onlyDescTitle)
        assertEquals("ulgendev", onlyDescAuthor)

        val (emptyTitle, emptyAuthor) = extractor.parseInstagramTitleAndAuthor("Instagram", null)
        assertNull(emptyTitle)
        assertNull(emptyAuthor)
    }

    @Test
    fun instagramShortcodeToMediaId_convertsStandardAndRejectsInvalid() {
        // Bilinen Instagram shortcode: Cx1234 -> standart Base64url decoding doğrulaması
        // B -> 1, C -> 2, D -> 3 ... : "BC" = 1*64 + 2 = 66
        assertEquals("66", SocialImageExtractor.instagramShortcodeToMediaId("BC"))
        // Raporlanan kullanıcı örneği: DgSEDGdIdkt geçerli sayısal media_id üretmeli
        val converted = SocialImageExtractor.instagramShortcodeToMediaId("DgSEDGdIdkt")
        assertTrue(!converted.isNullOrBlank() && converted.all(Char::isDigit))
        assertNull(SocialImageExtractor.instagramShortcodeToMediaId(""))
        assertNull(SocialImageExtractor.instagramShortcodeToMediaId("invalid!slug"))
    }

    @Test
    fun appendDownscaleIfSingleResolution_preservesMultiVideoCarouselWithoutDownscales() {
        val slide1 = com.ulgentube.app.domain.model.MediaFormatOption(
            id = "slide_1",
            label = "Slayt 1 • 1080p Video",
            sublabel = "Instagram Doğrudan",
            category = com.ulgentube.app.domain.model.MediaCategory.VIDEO,
            extension = "mp4",
            resolutionHeight = 1080,
            directUrl = "https://cdn.example.com/1.mp4"
        )
        val slide2 = slide1.copy(
            id = "slide_2",
            label = "Slayt 2 • 1080p Video",
            directUrl = "https://cdn.example.com/2.mp4"
        )

        val multiResult = extractor.appendDownscaleIfSingleResolution(listOf(slide1, slide2))
        assertEquals(2, multiResult.size)

        val singleResult = extractor.appendDownscaleIfSingleResolution(listOf(slide1))
        assertTrue(singleResult.size > 1)
    }

    @Test
    fun parseInstagramSsrScriptJson_extractsSixSlidesIncludingMissingDimsAndVideo() {
        val html = """
            <html><head>
            <meta property="og:title" content="SineGeeks on Instagram: &quot;Avengers Test&quot;" />
            </head><body>
            <script type="application/json">{"require":[["ScheduledServerJS","handle",null,[{"code":"DhFNPQQCGqO","user":{"username":"sinegeeks"},"caption":{"text":"Secret Wars 6 slayt"},"carousel_media":[
              {"image_versions2":{"candidates":[{"url":"https://scontent.cdninstagram.com/s1.jpg?ig_cache_key=MQ%3D%3D"}]}},
              {"original_width":1080,"original_height":1350,"image_versions2":{"candidates":[{"url":"https://scontent.cdninstagram.com/s2.jpg?ig_cache_key=Mg%3D%3D"}]}},
              {"image_versions2":{"candidates":[{"url":"https://scontent.cdninstagram.com/s3.jpg?ig_cache_key=Mw%3D%3D","width":1080,"height":1350}]}},
              {"image_versions2":{"candidates":[{"url":"https://scontent.cdninstagram.com/s4.jpg?ig_cache_key=NA%3D%3D"}]}},
              {"video_versions":[{"url":"https://scontent.cdninstagram.com/v5.mp4?ig_cache_key=NQ%3D%3D","width":720,"height":1280}],"image_versions2":{"candidates":[{"url":"https://scontent.cdninstagram.com/v5_thumb.jpg"}]}},
              {"image_versions2":{"candidates":[{"url":"https://scontent.cdninstagram.com/s6.jpg?ig_cache_key=Ng%3D%3D"}]}}
            ]}]]]}</script>
            </body></html>
        """.trimIndent()

        val media = extractor.parseInstagramSsrScriptJson(
            originalUrl = "https://www.instagram.com/p/DhFNPQQCGqO/",
            shortcode = "DhFNPQQCGqO",
            html = html
        )

        assertTrue(media != null)
        assertEquals("@sinegeeks", media?.author)
        assertEquals("Secret Wars 6 slayt", media?.title)
        assertEquals(5, media?.imageItems?.size)
        assertTrue((media?.videoFormats?.size ?: 0) >= 1)
        assertEquals("Fotoğraf 1", media?.imageItems?.get(0)?.label)
        assertEquals("Fotoğraf 2 (1080x1350)", media?.imageItems?.get(1)?.label)
        assertEquals("Fotoğraf 3 (1080x1350)", media?.imageItems?.get(2)?.label)
        assertEquals("Slayt 5 • 720p Video", media?.videoFormats?.firstOrNull()?.label)
    }
}
