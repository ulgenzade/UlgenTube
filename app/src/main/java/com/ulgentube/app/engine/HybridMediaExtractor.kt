package com.ulgentube.app.engine

import com.ulgentube.app.domain.model.ExtractedMedia
import com.ulgentube.app.domain.model.PlatformType
import com.ulgentube.app.util.UrlSanitizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Çift motorlu akıllı medya ayrıştırıcı:
 * - Doğrudan görsellerde direkt [SocialImageExtractor] kullanır.
 * - X/Twitter ve Reddit'te hızlı fotoğraf/galeri analizi ile [YtDlpEngine] video/ses analizini birleştirir.
 * - Diğer tüm platformlarda önce [YtDlpEngine] dener, başarısız olursa (fotoğraf postu, pin vb.)
 *   otomatik [SocialImageExtractor] fallback'ine geçer.
 */
class HybridMediaExtractor(
    private val ytDlpEngine: YtDlpEngine,
    private val socialImageExtractor: SocialImageExtractor,
    private val youTubeInnertubeEngine: YouTubeInnertubeEngine? = null,
    private val appContext: android.content.Context? = null,
    private val settingsRepository: com.ulgentube.app.data.local.SettingsRepository? = null,
    private val cookieRepository: CookieRepository? = null,
    private val poTokenProvider: YouTubePoTokenProvider? = null
) {

    /**
     * Ham metin veya URL'yi güvenli şekilde temizler ve birleşik [ExtractedMedia] döndürür.
     */
    suspend fun analyze(rawInput: String): Result<ExtractedMedia> = withContext(Dispatchers.IO) {
        val cleanUrl = UrlSanitizer.extractFirstValidUrl(rawInput)
            ?: return@withContext Result.failure(
                IllegalArgumentException("Geçerli bir http:// veya https:// bağlantısı bulunamadı.")
            )

        val platform = UrlSanitizer.detectPlatform(cleanUrl)

        runCatching {
            if (platform != PlatformType.DIRECT_IMAGE && YtDlpEngine.isLikelyPlaylistUrl(cleanUrl)) {
                if (platform == PlatformType.YOUTUBE && youTubeInnertubeEngine != null) {
                    val fastAlbumOrPlaylist = runCatching {
                        youTubeInnertubeEngine.fetchPlaylistOrAlbumInfo(cleanUrl)
                    }.getOrNull()
                    if (fastAlbumOrPlaylist != null && fastAlbumOrPlaylist.playlistEntries.size >= 2) {
                        return@runCatching fastAlbumOrPlaylist.copy(isPlaylist = true)
                    }
                }
                val playlistSettings = settingsRepository?.getCurrentSettings()
                val usePlaylistCookies = (playlistSettings?.cookiesEnabled ?: true) &&
                    cookieRepository?.hasCookiesForPlatform(platform) == true
                val playlistMedia = runCatching {
                    ytDlpEngine.fetchPlaylistInfo(cleanUrl, platform, useCookies = usePlaylistCookies)
                }.getOrNull()
                if (playlistMedia != null && playlistMedia.playlistEntries.size >= 2) {
                    return@runCatching playlistMedia.copy(isPlaylist = true)
                }
            }

            val extracted = when {
                SocialImageExtractor.isRedgifsUrl(cleanUrl) -> {
                    analyzeRedgifsFast(cleanUrl)
                }

                platform == PlatformType.DIRECT_IMAGE -> {
                    socialImageExtractor.extract(cleanUrl, platform)
                }

                platform == PlatformType.YOUTUBE -> {
                    analyzeYouTubeFast(cleanUrl)
                }

                platform == PlatformType.TWITTER_X -> {
                    analyzeSocialHybrid(cleanUrl, platform)
                }

                platform == PlatformType.REDDIT -> {
                    analyzeRedditHybrid(cleanUrl)
                }

                platform == PlatformType.INSTAGRAM -> {
                    analyzeInstagramFast(cleanUrl)
                }

                else -> {
                    analyzeYtDlpWithImageFallback(cleanUrl, platform)
                }
            }
            ensureAudioOptionsForVideo(extracted)
        }.onFailure { err ->
            com.ulgentube.app.util.DiagnosticLogManager.recordError(
                tag = "Analyze",
                summary = "Bağlantı çözümlenemedi (${platform.displayName})",
                throwable = err,
                metadata = mapOf("url" to cleanUrl, "platform" to platform.name)
            )
        }
    }

    /**
     * Twitter/X ve Reddit için önce hızlıca [SocialImageExtractor] çalıştırır.
     * Video içeriyorsa (veya görsel bulunamadıysa) [YtDlpEngine] ile yüksek kalite video/ses
     * seçeneklerini de alıp iki sonucu tek bir [ExtractedMedia] içinde birleştirir.
     */
    private suspend fun analyzeSocialHybrid(
        url: String,
        platform: PlatformType
    ): ExtractedMedia {
        val socialResult = runCatching {
            socialImageExtractor.extract(url, platform)
        }.getOrNull()

        val shouldQueryYtDlp = socialResult == null ||
            socialResult.videoFormats.isNotEmpty() ||
            socialResult.imageItems.isEmpty()

        val ytResult = if (shouldQueryYtDlp) {
            runCatching { ytDlpEngine.fetchMediaInfo(url, platform) }.getOrNull()
        } else {
            null
        }

        return when {
            ytResult != null && socialResult != null -> mergeResults(
                primary = ytResult,
                secondary = socialResult
            )
            ytResult != null -> ytResult
            socialResult != null -> socialResult
            else -> throw IllegalStateException(
                "${platform.displayName} içeriği analiz edilemedi. Bağlantının herkese açık olduğundan emin olun."
            )
        }
    }

    /**
     * Reddit için hızlı görsel/galeri/crosspost çıkarma ([SocialImageExtractor]) ile
     * sesli `v.redd.it` mux ([YtDlpEngine]) arasında akıllı hibrit yönlendirme yapar.
     * Saf görsel/galeri gönderileri yt-dlp hatasına takılmadan anında döndürülür.
     */
    private suspend fun analyzeRedditHybrid(url: String): ExtractedMedia {
        val socialAttempt = runCatching {
            socialImageExtractor.extract(url, PlatformType.REDDIT)
        }
        val socialResult = socialAttempt.getOrNull()

        // Saf görsel/galeri gönderisi ise yt-dlp'ye düşmeden doğrudan döndür (18+ yer tutucu veya video önizleme JPG hariç)
        val isRedditAgeGate = socialResult?.title?.let { t ->
            val lower = t.lowercase(java.util.Locale.ROOT)
            lower.contains("yetişkinlere yönelik") || lower.contains("mature content") || lower.contains("over 18")
        } == true
        val looksLikeVideoPreview = socialResult?.imageItems?.any {
            SocialImageExtractor.isVideoPreviewImageUrl(it.url)
        } == true
        val hasDirectPlayableVideo = socialResult?.videoFormats?.any { !it.directUrl.isNullOrBlank() } == true
        if (socialResult != null && !isRedditAgeGate && (
                (!looksLikeVideoPreview && socialResult.imageItems.isNotEmpty() && socialResult.videoFormats.isEmpty()) ||
                    hasDirectPlayableVideo
            )
        ) {
            return socialResult
        }

        val targetUrl = socialResult?.originalUrl?.takeIf { it.isNotBlank() }
            ?: runCatching { socialImageExtractor.resolveRedditCanonicalUrl(url) }.getOrDefault(url)

        val settings = settingsRepository?.getCurrentSettings()
        val useCookies = (settings?.cookiesEnabled ?: true) &&
            cookieRepository?.hasCookiesForPlatform(PlatformType.REDDIT) == true
        val ytAttempt = runCatching {
            ytDlpEngine.fetchMediaInfo(targetUrl, PlatformType.REDDIT, useCookies = useCookies)
        }
        val ytResult = ytAttempt.getOrNull()

        return when {
            ytResult != null && socialResult != null -> mergeResults(
                primary = ytResult,
                secondary = socialResult
            )
            ytResult != null -> ytResult
            socialResult != null && !isRedditAgeGate && (!looksLikeVideoPreview || socialResult.videoFormats.isNotEmpty()) -> socialResult
            else -> throw IllegalStateException(
                com.ulgentube.app.util.ErrorMessageSanitizer.sanitize(
                    throwable = ytAttempt.exceptionOrNull() ?: socialAttempt.exceptionOrNull(),
                    fallback = "Reddit içeriği analiz edilemedi. 18+ veya korumalı bir video ise Ayarlar'dan Reddit oturumu açarak tekrar deneyin."
                )
            )
        }
    }

    /**
     * Doğrudan Redgifs bağlantıları için önce resmi Redgifs v2 API motorunu ([SocialImageExtractor])
     * çalıştırır; başarısız olursa `yt-dlp` yedeğine geçer.
     */
    private suspend fun analyzeRedgifsFast(url: String): ExtractedMedia {
        val apiAttempt = runCatching {
            socialImageExtractor.extract(url, PlatformType.OTHER)
        }
        val apiMedia = apiAttempt.getOrNull()
        if (apiMedia != null && (apiMedia.videoFormats.isNotEmpty() || apiMedia.imageItems.isNotEmpty())) {
            return apiMedia
        }
        val ytAttempt = runCatching {
            ytDlpEngine.fetchMediaInfo(url, PlatformType.OTHER)
        }
        if (ytAttempt.isSuccess) {
            return ytAttempt.getOrThrow()
        }
        throw IllegalStateException(
            com.ulgentube.app.util.ErrorMessageSanitizer.sanitize(
                throwable = ytAttempt.exceptionOrNull() ?: apiAttempt.exceptionOrNull(),
                fallback = "Redgifs videosu analiz edilemedi. Lütfen bağlantıyı kontrol edip tekrar deneyin."
            )
        )
    }

    /**
     * YouTube için her zaman önce hızlı Innertube (`IOS_PRODUCER`/`IOS`/`ANDROID`) motorunu
     * çalıştırır; böylece başka platform çerezleri veya yt-dlp istemci hataları tüm çözünürlüklerin
     * (720p/1080p/4K) listelenmesini engellemez. Yalnızca Innertube başarısız olursa (ör. yaş/üyelik
     * kısıtı) geçerli YouTube oturum çerezleriyle `yt-dlp` yedeğine düşer.
     */
    private suspend fun analyzeYouTubeFast(url: String): ExtractedMedia {
        val settings = settingsRepository?.getCurrentSettings()
        val hasYouTubeAuthCookies = settings?.cookiesEnabled == true &&
            cookieRepository?.hasYouTubeAuthCookies() == true

        val poPair = if (settings?.poTokenEnabled == true) {
            runCatching { poTokenProvider?.getOrFetchPoToken() }.getOrNull()
        } else {
            null
        }
        val poToken = poPair?.poToken?.takeIf { it.isNotBlank() }
        val visitorData = poPair?.visitorData?.takeIf { it.isNotBlank() }

        var ytError: Throwable? = null
        var innertubeError: Throwable? = null

        val innertubeResult = youTubeInnertubeEngine?.let { engine ->
            runCatching {
                engine.fetchVideoInfo(
                    url = url,
                    poToken = poToken,
                    visitorData = visitorData
                )
            }
        }
        val innertubeMedia = innertubeResult?.getOrNull()
        if (innertubeMedia != null &&
            (innertubeMedia.videoFormats.isNotEmpty() || innertubeMedia.audioFormats.isNotEmpty())
        ) {
            return innertubeMedia
        }
        innertubeError = innertubeResult?.exceptionOrNull()

        val ytAuthResult = runCatching {
            ytDlpEngine.fetchMediaInfo(
                url = url,
                platform = PlatformType.YOUTUBE,
                useCookies = hasYouTubeAuthCookies,
                poToken = poToken,
                visitorData = visitorData
            )
        }
        if (ytAuthResult.isSuccess) return ytAuthResult.getOrThrow()
        ytError = ytAuthResult.exceptionOrNull()

        if (hasYouTubeAuthCookies) {
            val ytAnonResult = runCatching {
                ytDlpEngine.fetchMediaInfo(
                    url = url,
                    platform = PlatformType.YOUTUBE,
                    useCookies = false,
                    poToken = poToken,
                    visitorData = visitorData
                )
            }
            if (ytAnonResult.isSuccess) return ytAnonResult.getOrThrow()
            ytError = ytAnonResult.exceptionOrNull()
        }

        val err = ytError ?: innertubeError
        throw IllegalStateException(
            com.ulgentube.app.util.ErrorMessageSanitizer.sanitize(
                throwable = err,
                fallback = "YouTube videosu analiz edilemedi. Lütfen tekrar deneyin."
            )
        )
    }

    /**
     * Instagram gönderileri için hesap-güvenli, anonim-öncelikli ve tek oturumlu çözümleme:
     * 1) Anonim Hızlı HTTP Proxy (`vxinstagram`/`eeinstagram`) / Misafir GraphQL / Embed ([SocialImageExtractor])
     * 2) Tek oturumlu istemci: `yt-dlp` (`useCookies = hasSession`, `--sleep-requests 1`, `--retries 1`)
     * 3) Yalnızca oturum yoksa son çare anonim WebView ([WebViewMediaSniffer])
     */
    private suspend fun analyzeInstagramFast(url: String): ExtractedMedia {
        if (SocialImageExtractor.isInstagramStoryOrProfileUrl(url)) {
            return analyzeInstagramStoryOrProfile(url)
        }

        val settings = settingsRepository?.getCurrentSettings()
        val cookiesEnabled = settings?.cookiesEnabled ?: true
        val hasSession = cookiesEnabled && cookieRepository?.hasInstagramAuthCookies() == true

        val decodedUrl = runCatching { java.net.URLDecoder.decode(url, "UTF-8") }.getOrDefault(url)
        val shortcodeRegex = Regex("""instagram\.com/(?:p|reel|reels|tv)/([A-Za-z0-9_-]+)""", RegexOption.IGNORE_CASE)
        val shortcode = shortcodeRegex.find(url)?.groupValues?.getOrNull(1)
            ?: shortcodeRegex.find(decodedUrl)?.groupValues?.getOrNull(1)
        val isReelUrl = url.contains("/reel", ignoreCase = true) ||
            url.contains("/tv/", ignoreCase = true) ||
            decodedUrl.contains("/reel", ignoreCase = true) ||
            decodedUrl.contains("/tv/", ignoreCase = true)
        val cleanUrl = if (!shortcode.isNullOrBlank()) {
            val segment = if (isReelUrl) "reel" else "p"
            "https://www.instagram.com/$segment/$shortcode/"
        } else {
            url
        }

        // Aşama 1: Anonim Hızlı Çıkarma (%100 çerezsiz)
        val fastResult = runCatching {
            socialImageExtractor.extract(cleanUrl, PlatformType.INSTAGRAM)
        }
        val fastMedia = fastResult.getOrNull()

        val hasOnlySingleVisual = fastMedia != null &&
            fastMedia.imageItems.size <= 1 &&
            fastMedia.videoFormats.none { !it.directUrl.isNullOrBlank() && !it.id.contains("480") && !it.id.contains("360") }

        if (fastMedia != null && !hasOnlySingleVisual) {
            return fastMedia
        }

        // Aşama 2: Tek Oturumlu İstemci (yt-dlp; oturum varsa --cookies ile)
        val ytResult = runCatching {
            ytDlpEngine.fetchMediaInfo(cleanUrl, PlatformType.INSTAGRAM, useCookies = hasSession)
        }
        if (ytResult.isSuccess) {
            return ytResult.getOrThrow()
        }

        // Aşama 3: Yalnızca oturum yoksa anonim WebView yedeği (oturum varsa gizli WebView açılmaz)
        val ctx = appContext
        if (!hasSession && ctx != null) {
            val webViewMedia = runCatching {
                WebViewMediaSniffer.extractInstagramWithWebView(
                    context = ctx,
                    originalUrl = cleanUrl,
                    shortcode = shortcode,
                    hasAuthenticatedSession = false
                )
            }.getOrNull()
            if (webViewMedia != null && (webViewMedia.videoFormats.isNotEmpty() || webViewMedia.imageItems.isNotEmpty())) {
                if (fastMedia != null) {
                    val webViewTotal = webViewMedia.imageItems.size + webViewMedia.videoFormats.size
                    val fastTotal = fastMedia.imageItems.size + fastMedia.videoFormats.size
                    if (webViewTotal <= fastTotal && fastMedia.imageItems.isNotEmpty() && webViewMedia.videoFormats.isEmpty()) {
                        return fastMedia
                    }
                }
                return webViewMedia
            }
        }

        if (fastMedia != null) {
            return fastMedia
        }

        val sessionAwareMessage = if (hasSession) {
            "Instagram gönderisi çözümlenemedi. Ayarlar'dan yt-dlp motorunu güncelleyip tekrar deneyin veya gönderi gizli/kısıtlı olabilir."
        } else {
            "Bu Instagram gönderisi oturum gerektiriyor. Ayarlar'dan tarayıcı ile giriş yapıp tekrar deneyin."
        }

        val rawError = ytResult.exceptionOrNull() ?: fastResult.exceptionOrNull()
        val rawMsg = rawError?.message.orEmpty()
        if (rawMsg.contains("No video formats found", ignoreCase = true) ||
            rawMsg.contains("empty media response", ignoreCase = true) ||
            rawMsg.contains("login required", ignoreCase = true)
        ) {
            throw IllegalStateException(sessionAwareMessage)
        }

        throw IllegalStateException(
            com.ulgentube.app.util.ErrorMessageSanitizer.sanitize(
                throwable = rawError,
                fallback = sessionAwareMessage
            )
        )
    }

    /**
     * Instagram Hikaye (`/stories/`), Öne Çıkan (`/highlights/`, `/s/`) ve Profil URL'lerini
     * tek oturumlu [YtDlpEngine] (`useCookies = hasSession`) ve anonim [SocialImageExtractor]
     * arasında güvenli şekilde yönlendirir.
     */
    private suspend fun analyzeInstagramStoryOrProfile(url: String): ExtractedMedia {
        val settings = settingsRepository?.getCurrentSettings()
        val cookiesEnabled = settings?.cookiesEnabled ?: true
        val hasSession = cookiesEnabled && cookieRepository?.hasInstagramAuthCookies() == true

        val ytPlaylistResult = runCatching {
            ytDlpEngine.fetchPlaylistInfo(url, PlatformType.INSTAGRAM, useCookies = hasSession)
        }.getOrNull()

        val socialResult = runCatching {
            socialImageExtractor.extract(url, PlatformType.INSTAGRAM)
        }
        val socialMedia = socialResult.getOrNull()

        if (ytPlaylistResult != null && socialMedia != null) {
            val ytScore = ytPlaylistResult.playlistEntries.size * 2 +
                ytPlaylistResult.videoFormats.size +
                ytPlaylistResult.imageItems.size
            val socialScore = socialMedia.playlistEntries.size * 2 +
                socialMedia.videoFormats.size +
                socialMedia.imageItems.size

            return if (ytScore >= socialScore) {
                ytPlaylistResult.copy(
                    thumbnailUrl = ytPlaylistResult.thumbnailUrl ?: socialMedia.thumbnailUrl,
                    imageItems = (ytPlaylistResult.imageItems + socialMedia.imageItems).distinctBy { it.url }
                )
            } else {
                socialMedia.copy(
                    playlistEntries = socialMedia.playlistEntries.ifEmpty { ytPlaylistResult.playlistEntries },
                    isPlaylist = socialMedia.isPlaylist || ytPlaylistResult.playlistEntries.size >= 2
                )
            }
        }

        if (ytPlaylistResult != null) return ytPlaylistResult
        if (socialMedia != null) return socialMedia

        val ytSingleResult = runCatching {
            ytDlpEngine.fetchMediaInfo(url, PlatformType.INSTAGRAM, useCookies = hasSession)
        }
        if (ytSingleResult.isSuccess) {
            return ytSingleResult.getOrThrow()
        }

        // Son yedek: Yalnızca oturum yoksa anonim WebView üzerinden yakala
        val ctx = appContext
        if (!hasSession && ctx != null) {
            val webViewMedia = runCatching {
                WebViewMediaSniffer.extractInstagramWithWebView(
                    context = ctx,
                    originalUrl = url,
                    shortcode = null,
                    hasAuthenticatedSession = false
                )
            }.getOrNull()
            if (webViewMedia != null && (webViewMedia.videoFormats.isNotEmpty() || webViewMedia.imageItems.isNotEmpty())) {
                return webViewMedia
            }
        }

        throw IllegalStateException(
            com.ulgentube.app.util.ErrorMessageSanitizer.sanitize(
                throwable = ytSingleResult.exceptionOrNull() ?: socialResult.exceptionOrNull(),
                fallback = "Instagram hikaye/profil içeriği analiz edilemedi. Gönderi gizli veya kısıtlı olabilir."
            )
        )
    }

    /**
     * YouTube, TikTok, Instagram, Facebook, Pinterest, SoundCloud vb. sitelerde
     * önce yt-dlp dener; fotoğraf gönderisi veya desteklenmeyen sayfa durumunda görsel çıkarıcıya düşer.
     */
    private suspend fun analyzeYtDlpWithImageFallback(
        url: String,
        platform: PlatformType
    ): ExtractedMedia {
        val settings = settingsRepository?.getCurrentSettings()
        val useCookies = (settings?.cookiesEnabled ?: true) &&
            cookieRepository?.hasCookiesForPlatform(platform) == true
        val ytResult = runCatching {
            ytDlpEngine.fetchMediaInfo(url, platform, useCookies = useCookies)
        }

        if (ytResult.isSuccess) {
            return ytResult.getOrThrow()
        }

        // Saf video/ses platformlarında (YouTube, Kick, Twitch vb.) yt-dlp başarısız olursa
        // kullanıcıyı yanıltacak şekilde yalnızca sayfa kapak fotoğrafına düşme; gerçek hatayı bildir.
        val allowImageFallback = platform !in setOf(
            PlatformType.YOUTUBE,
            PlatformType.KICK,
            PlatformType.TWITCH,
            PlatformType.SOUNDCLOUD,
            PlatformType.VIMEO
        )

        val imageFallback = if (allowImageFallback) {
            runCatching { socialImageExtractor.extract(url, platform) }
        } else {
            Result.failure(ytResult.exceptionOrNull() ?: IllegalStateException("Bağlantı analiz edilemedi."))
        }

        if (imageFallback.isSuccess) {
            return imageFallback.getOrThrow()
        }

        val ytError = ytResult.exceptionOrNull()
        val imgError = imageFallback.exceptionOrNull()
        throw IllegalStateException(
            com.ulgentube.app.util.ErrorMessageSanitizer.sanitize(
                throwable = ytError ?: imgError,
                fallback = "Bağlantı analiz edilemedi. Ayarlar'dan yt-dlp motorunu güncelleyip tekrar deneyin."
            )
        )
    }

    /**
     * İki motorun çıktılarını (video/ses formatları + tüm fotoğraflar/kapak görseli) tekilleştirerek birleştirir.
     */
    private fun mergeResults(
        primary: ExtractedMedia,
        secondary: ExtractedMedia
    ): ExtractedMedia {
        val mergedImages = buildList {
            val seen = linkedSetOf<String>()
            secondary.imageItems.forEach { item ->
                if (seen.add(item.url)) add(item)
            }
            primary.imageItems.forEach { item ->
                if (seen.add(item.url)) add(item)
            }
        }

        val mergedVideos = primary.videoFormats.ifEmpty { secondary.videoFormats }
        val duration = primary.durationSeconds ?: secondary.durationSeconds
        val mergedAudio = primary.audioFormats.ifEmpty { secondary.audioFormats }.ifEmpty {
            if (mergedVideos.isNotEmpty()) {
                YtDlpEngine.buildDefaultAudioFormats(
                    formats = emptyList(),
                    durationSeconds = duration,
                    directSourceUrl = mergedVideos.firstOrNull()?.directUrl
                )
            } else {
                emptyList()
            }
        }

        return ExtractedMedia(
            originalUrl = primary.originalUrl,
            title = primary.title.takeIf { it.isNotBlank() && it != "Başlıksız Medya" }
                ?: secondary.title,
            author = primary.author ?: secondary.author,
            durationSeconds = duration,
            thumbnailUrl = primary.thumbnailUrl ?: secondary.thumbnailUrl ?: mergedImages.firstOrNull()?.url,
            platform = primary.platform,
            videoFormats = mergedVideos,
            audioFormats = mergedAudio,
            imageItems = mergedImages,
            subtitles = primary.subtitles.ifEmpty { secondary.subtitles }
        )
    }

    /**
     * Video akışı bulunan hiçbir sonuçta sese çevirme seçeneklerinin boş kalmamasını garanti eder.
     */
    private fun ensureAudioOptionsForVideo(media: ExtractedMedia): ExtractedMedia {
        if (media.videoFormats.isEmpty() || media.audioFormats.isNotEmpty()) {
            return media
        }
        return media.copy(
            audioFormats = YtDlpEngine.buildDefaultAudioFormats(
                formats = emptyList(),
                durationSeconds = media.durationSeconds,
                directSourceUrl = media.videoFormats.firstOrNull()?.directUrl
            )
        )
    }
}
