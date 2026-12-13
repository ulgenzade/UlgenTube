package com.ulgentube.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.RecordVoiceOver
import kotlinx.coroutines.launch
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ulgentube.app.domain.model.AppSettings
import com.ulgentube.app.domain.model.DownloadTask
import com.ulgentube.app.domain.model.ExtractedMedia
import com.ulgentube.app.domain.model.ImageItem
import com.ulgentube.app.domain.model.MediaCategory
import com.ulgentube.app.domain.model.MediaFormatOption
import com.ulgentube.app.domain.model.PlatformType
import com.ulgentube.app.domain.model.PlaylistEntry
import com.ulgentube.app.domain.model.SubtitleOption
import com.ulgentube.app.ui.theme.AmberWarning
import com.ulgentube.app.ui.viewmodel.AnalyzeUiState
import com.ulgentube.app.ui.viewmodel.SharePopupViewModel
import com.ulgentube.app.util.FormatUtils
import java.util.Locale

/**
 * Hem [com.ulgentube.app.SharePopupActivity] hem [com.ulgentube.app.MainActivity]
 * tarafından kullanılan Snaptube tarzı medya analiz ve kalite seçim BottomSheet içeriği.
 */
@Composable
fun MediaDownloadSheetContent(
    state: AnalyzeUiState,
    settings: AppSettings = AppSettings(),
    onOpenDuplicate: (DownloadTask) -> Unit = {},
    onSelectFormat: (
        media: ExtractedMedia,
        option: MediaFormatOption,
        clipStartSeconds: Long?,
        clipEndSeconds: Long?,
        subtitleLang: String?,
        embedSubtitles: Boolean
    ) -> Unit,
    onSelectImage: (ExtractedMedia, ImageItem) -> Unit,
    onDownloadAllImages: (ExtractedMedia) -> Unit,
    onDownloadPlaylist: (List<PlaylistEntry>, PlatformType, Boolean) -> Unit = { _, _, _ -> },
    onPreviewStream: ((ExtractedMedia, String) -> Unit)? = null,
    onRetry: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeBottomInset = WindowInsets.navigationBars
        .asPaddingValues()
        .calculateBottomPadding()
        .coerceAtLeast(28.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = safeBottomInset + 20.dp)
    ) {
        AnimatedContent(
            targetState = state,
            transitionSpec = {
                (slideInVertically(tween(220)) { it / 18 } + fadeIn(tween(220))) togetherWith
                    fadeOut(tween(150))
            },
            label = "AnalyzeSheetTransition"
        ) { currentState ->
            when (currentState) {
                is AnalyzeUiState.Idle -> {
                    Spacer(modifier = Modifier.height(16.dp))
                }

                is AnalyzeUiState.Loading -> {
                    LoadingSheetSection(
                        url = currentState.url,
                        platform = currentState.platform,
                        onDismiss = onDismiss
                    )
                }

                is AnalyzeUiState.Error -> {
                    ErrorSheetSection(
                        message = currentState.message,
                        originalInput = currentState.originalInput,
                        onRetry = { onRetry(currentState.originalInput) },
                        onDismiss = onDismiss
                    )
                }

                is AnalyzeUiState.Success -> {
                    SuccessSheetSection(
                        media = currentState.media,
                        settings = settings,
                        duplicateTask = currentState.duplicateTask,
                        onOpenDuplicate = onOpenDuplicate,
                        onSelectFormat = { option, clipStart, clipEnd, subtitleLang, embedSub ->
                            onSelectFormat(
                                currentState.media,
                                option,
                                clipStart,
                                clipEnd,
                                subtitleLang,
                                embedSub
                            )
                        },
                        onSelectImage = { image -> onSelectImage(currentState.media, image) },
                        onDownloadAllImages = { onDownloadAllImages(currentState.media) },
                        onDownloadPlaylist = { entries, audioOnly ->
                            onDownloadPlaylist(entries, currentState.media.platform, audioOnly)
                        },
                        onPreviewStream = onPreviewStream,
                        onDismiss = onDismiss
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingSheetSection(
    url: String,
    platform: PlatformType,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlatformBadge(platform = platform)
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Kapat",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(44.dp),
                strokeWidth = 3.5.dp,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Bağlantı analiz ediliyor...",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = url,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun ErrorSheetSection(
    message: String,
    originalInput: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    val detectedPlatform = remember(originalInput) {
        if (originalInput.isNotBlank()) com.ulgentube.app.util.UrlSanitizer.detectPlatform(originalInput)
        else PlatformType.OTHER
    }
    val supportsInAppLogin = detectedPlatform in setOf(
        PlatformType.INSTAGRAM,
        PlatformType.YOUTUBE,
        PlatformType.TWITTER_X,
        PlatformType.TIKTOK,
        PlatformType.REDDIT
    )
    val suggestsLogin = remember(message, detectedPlatform) {
        val lower = message.lowercase(Locale.ROOT)
        supportsInAppLogin && (
            lower.contains("giriş") ||
                lower.contains("oturum") ||
                lower.contains("gizli") ||
                lower.contains("cookie") ||
                lower.contains("hikaye") ||
                lower.contains("story") ||
                lower.contains("401") ||
                lower.contains("403") ||
                detectedPlatform == PlatformType.INSTAGRAM
            )
    }
    var showLoginDialog by remember { mutableStateOf(false) }

    if (showLoginDialog) {
        com.ulgentube.app.ui.screens.InAppCookieLoginDialog(
            initialPlatform = detectedPlatform,
            onSaveAndClose = {
                showLoginDialog = false
                coroutineScope.launch {
                    val app = context.applicationContext as? com.ulgentube.app.UlgenTubeApp
                    if (app != null) {
                        val synced = app.container.cookieRepository.syncFromWebViewCookieManager()
                        if (synced.isSuccess) {
                            app.container.settingsRepository.setCookiesEnabled(true)
                            android.widget.Toast.makeText(
                                context,
                                "Oturum kaydedildi, bağlantı yeniden çözümleniyor...",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                            onRetry()
                        } else {
                            android.widget.Toast.makeText(
                                context,
                                synced.exceptionOrNull()?.message ?: "Önce hesabınıza giriş yapın.",
                                android.widget.Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            },
            onDismiss = { showLoginDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.errorContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Bağlantı Çözümlenemedi",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (suggestsLogin) {
                "$message\n\nAşağıdaki butonla ${detectedPlatform.displayName} hesabınıza yerel olarak giriş yapabilirsiniz; çerezler otomatik oluşturulur."
            } else {
                message
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(18.dp))

        if (suggestsLogin) {
            Button(
                onClick = { showLoginDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.LockOpen,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${detectedPlatform.displayName} ile Oturum Aç & Tekrar Dene",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Kapat")
            }

            if (originalInput.isNotBlank()) {
                Button(
                    onClick = onRetry,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (suggestsLogin) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.primary,
                        contentColor = if (suggestsLogin) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Tekrar Dene",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        TextButton(
            onClick = {
                val copied = com.ulgentube.app.util.DiagnosticLogManager.copyReportToClipboard(
                    context = context,
                    extraContext = "URL: $originalInput\nMesaj: $message"
                )
                android.widget.Toast.makeText(
                    context,
                    if (copied) "Teknik hata raporu panoya kopyalandı" else "Rapor kopyalanamadı",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        ) {
            Text(
                text = "Teknik Hata Raporunu Kopyala",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SuccessSheetSection(
    media: ExtractedMedia,
    settings: AppSettings,
    duplicateTask: DownloadTask? = null,
    onOpenDuplicate: (DownloadTask) -> Unit = {},
    onSelectFormat: (MediaFormatOption, Long?, Long?, String?, Boolean) -> Unit,
    onSelectImage: (ImageItem) -> Unit,
    onDownloadAllImages: () -> Unit,
    onDownloadPlaylist: (List<PlaylistEntry>, Boolean) -> Unit = { _, _ -> },
    onPreviewStream: ((ExtractedMedia, String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val memoryScope = androidx.compose.runtime.rememberCoroutineScope()
    val previewStreamUrl = remember(media.videoFormats) {
        val muxedUrl = media.videoFormats.firstOrNull { fmt ->
            val url = fmt.directUrl
            !url.isNullOrBlank() &&
                !url.contains(com.ulgentube.app.engine.YouTubeInnertubeEngine.DUAL_STREAM_SEPARATOR) &&
                url.startsWith("http")
        }?.directUrl

        muxedUrl ?: media.videoFormats
            .mapNotNull { fmt ->
                fmt.directUrl
                    ?.substringBefore(com.ulgentube.app.engine.YouTubeInnertubeEngine.DUAL_STREAM_SEPARATOR)
                    ?.takeIf { it.startsWith("http") }
            }
            .firstOrNull()
    }

    // 1. Duplicate Uyarı Banner'ı
    var lastDuplicateTask by remember { mutableStateOf(duplicateTask) }
    if (duplicateTask != null) {
        lastDuplicateTask = duplicateTask
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
    ) {
        AnimatedVisibility(
            visible = duplicateTask != null,
            enter = fadeIn(tween(200)) + expandVertically(),
            exit = fadeOut(tween(150)) + shrinkVertically()
        ) {
            lastDuplicateTask?.let { dupTask ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    DuplicateWarningBanner(
                        onOpen = { onOpenDuplicate(dupTask) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        // Üst Medya Özet Kartı
        MediaSummaryHeader(
            media = media,
            onPreviewClick = if (onPreviewStream != null && !previewStreamUrl.isNullOrBlank()) {
                { onPreviewStream(media, previewStreamUrl) }
            } else {
                null
            },
            onDismiss = onDismiss
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Oynatma Listesi (Playlist) Görünümü
        if (media.isPlaylist && media.playlistEntries.isNotEmpty()) {
            PlaylistSelectionSection(
                entries = media.playlistEntries,
                onDownloadSelected = onDownloadPlaylist
            )
            return
        }

        // 3. Normal Medya Görünümü
        val availableTabs = remember(media) {
            buildList {
                if (media.videoFormats.isNotEmpty()) add(MediaCategory.VIDEO)
                if (media.audioFormats.isNotEmpty()) add(MediaCategory.AUDIO)
                if (media.imageItems.isNotEmpty()) add(MediaCategory.IMAGE)
            }
        }

        val initialTab = remember(media) {
            when {
                media.videoFormats.isNotEmpty() -> MediaCategory.VIDEO
                media.audioFormats.isNotEmpty() -> MediaCategory.AUDIO
                else -> MediaCategory.IMAGE
            }
        }

        var selectedTab by remember(media.originalUrl) { mutableStateOf(initialTab) }

        // Kırpma (Clip / Trim) Durumu
        val totalDuration = media.durationSeconds ?: 0L
        val supportsClipping = (media.videoFormats.isNotEmpty() || media.audioFormats.isNotEmpty()) &&
            totalDuration > 5L
        var clipStartText by remember(media.originalUrl) { mutableStateOf("00:00") }
        var clipEndText by remember(media.originalUrl) {
            mutableStateOf(FormatUtils.formatDuration(totalDuration).ifBlank { "00:00" })
        }

        // Altyazı ve Dublaj (Ses Dili) Seçim Durumu
        var selectedSubtitleLang by remember(media.originalUrl) { mutableStateOf<String?>(null) }
        var embedSubtitles by remember(media.originalUrl) { mutableStateOf(true) }
        var selectedAudioTrack by remember(media.originalUrl, settings.preferredDubLang) {
            val savedLang = settings.preferredDubLang.trim().lowercase(Locale.ROOT)
            val preferred = if (savedLang.isNotBlank()) {
                media.audioTracks.firstOrNull { it.langCode.startsWith(savedLang, ignoreCase = true) }
            } else {
                null
            }
            mutableStateOf(
                preferred
                    ?: media.audioTracks.firstOrNull { it.isDefault }
                    ?: media.audioTracks.firstOrNull()
            )
        }

        fun resolveClipBounds(): Pair<Long?, Long?> {
            if (!supportsClipping) return null to null
            val parsedStart = parseTimeToSeconds(clipStartText) ?: return null to null
            val parsedEnd = parseTimeToSeconds(clipEndText) ?: return null to null
            val start = parsedStart.coerceIn(0L, totalDuration)
            val end = parsedEnd.coerceIn(0L, totalDuration)
            return if (end > start && (start > 0L || end < totalDuration)) {
                start to end
            } else {
                null to null
            }
        }

        // Aynı dosya zaten indirilmişse kullanıcıya "İçeriği Göster / Yine de İndir" soran onay penceresi
        var pendingDuplicateOption by remember(media.originalUrl) { mutableStateOf<MediaFormatOption?>(null) }

        fun executeFormatNow(option: MediaFormatOption) {
            val (clipStart, clipEnd) = resolveClipBounds()
            val subLang = if (option.category == MediaCategory.VIDEO) selectedSubtitleLang else null
            val embed = subLang != null && embedSubtitles
            val chosenTrack = selectedAudioTrack
            val effectiveOption = if (
                chosenTrack != null &&
                media.audioTracks.size > 1 &&
                option.directUrl != null &&
                option.directUrl.contains(com.ulgentube.app.engine.YouTubeInnertubeEngine.DUAL_STREAM_SEPARATOR)
            ) {
                val videoPart = option.directUrl.substringBefore(com.ulgentube.app.engine.YouTubeInnertubeEngine.DUAL_STREAM_SEPARATOR)
                val needsWebmAudio = option.extension.equals("webm", ignoreCase = true) ||
                    option.videoCodec.equals("VP9", ignoreCase = true)
                val chosenAudioUrl = if (needsWebmAudio && !chosenTrack.webmDirectUrl.isNullOrBlank()) {
                    chosenTrack.webmDirectUrl
                } else {
                    chosenTrack.directUrl
                }
                val updatedLabel = if (!chosenTrack.isDefault) "${option.label} • ${chosenTrack.label}" else option.label
                val langSafe = chosenTrack.langCode.substringBefore('-').takeIf { it.matches(Regex("""^[a-z]{2,3}$""")) }
                val langSelector = if (langSafe != null) {
                    val h = option.resolutionHeight
                    if (h > 0) {
                        "bestvideo[height<=$h][ext=mp4]+bestaudio[language=$langSafe][ext=m4a]/bestvideo[height<=$h]+bestaudio[language=$langSafe]/bestvideo[height<=$h]+bestaudio/best"
                    } else {
                        "bestvideo+bestaudio[language=$langSafe]/bestvideo+bestaudio/best"
                    }
                } else {
                    option.ytDlpFormatSelector
                }
                option.copy(
                    label = updatedLabel,
                    directUrl = "$videoPart${com.ulgentube.app.engine.YouTubeInnertubeEngine.DUAL_STREAM_SEPARATOR}$chosenAudioUrl",
                    ytDlpFormatSelector = langSelector
                )
            } else if (
                chosenTrack != null &&
                media.audioTracks.size > 1 &&
                option.category == MediaCategory.AUDIO
            ) {
                val updatedLabel = if (!chosenTrack.isDefault) "${option.label} • ${chosenTrack.label}" else option.label
                val langSafe = chosenTrack.langCode.substringBefore('-').takeIf { it.matches(Regex("""^[a-z]{2,3}$""")) }
                val langAudioSel = if (langSafe != null) {
                    "bestaudio[language=$langSafe]/bestaudio"
                } else {
                    option.ytDlpFormatSelector
                }
                option.copy(
                    label = updatedLabel,
                    directUrl = chosenTrack.directUrl,
                    ytDlpFormatSelector = langAudioSel
                )
            } else {
                option
            }
            // Akıllı Hafıza: Son seçilen kalite ve dublaj dilini otomatik hatırla
            val app = context.applicationContext as? com.ulgentube.app.UlgenTubeApp
            if (app != null) {
                memoryScope.launch {
                    if (option.category == MediaCategory.VIDEO && option.resolutionHeight > 0) {
                        val rememberedQuality = when {
                            option.resolutionHeight >= 2160 -> "2160p"
                            option.resolutionHeight >= 1440 -> "1440p"
                            option.resolutionHeight >= 1080 -> "1080p"
                            option.resolutionHeight >= 720 -> "720p"
                            else -> "480p"
                        }
                        runCatching { app.container.settingsRepository.setDefaultVideoQuality(rememberedQuality) }
                    }
                    if (chosenTrack != null && media.audioTracks.size > 1) {
                        runCatching { app.container.settingsRepository.setPreferredDubLang(chosenTrack.langCode) }
                    }
                }
            }
            onSelectFormat(effectiveOption, clipStart, clipEnd, subLang, embed)
        }

        fun dispatchFormat(option: MediaFormatOption) {
            if (duplicateTask != null) {
                pendingDuplicateOption = option
            } else {
                executeFormatNow(option)
            }
        }

        val dupTargetOption = pendingDuplicateOption
        if (dupTargetOption != null && duplicateTask != null) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { pendingDuplicateOption = null },
                title = {
                    Text(
                        text = "Bu içerik zaten indirildi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                text = {
                    Text(
                        text = "\"${duplicateTask.fileName}\" zaten kütüphanende mevcut. Yine de yeniden indirmek ister misin?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val opt = dupTargetOption
                            pendingDuplicateOption = null
                            executeFormatNow(opt)
                        }
                    ) {
                        Text("Yine de İndir")
                    }
                },
                dismissButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { pendingDuplicateOption = null }) {
                            Text("Vazgeç")
                        }
                        OutlinedButton(
                            onClick = {
                                pendingDuplicateOption = null
                                onOpenDuplicate(duplicateTask)
                            }
                        ) {
                            Text("İçeriği Göster")
                        }
                    }
                }
            )
        }

        // Önerilen / Tek Tıkla Hızlı İndir Kartı
        val bestVideo = remember(media.videoFormats, settings.defaultVideoQuality) {
            SharePopupViewModel.pickPreferredVideoFormat(
                media.videoFormats,
                settings.defaultVideoQuality
            )
        }
        val bestAudio = remember(media.audioFormats, settings.defaultAudioFormat) {
            SharePopupViewModel.pickPreferredAudioFormat(
                media.audioFormats,
                settings.defaultAudioFormat
            )
        }

        if (bestVideo != null || bestAudio != null) {
            QuickDownloadActionRow(
                bestVideo = bestVideo,
                bestAudio = bestAudio,
                onQuickVideo = { bestVideo?.let { dispatchFormat(it) } },
                onQuickAudio = { bestAudio?.let { dispatchFormat(it) } }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Kompakt Tek Satırlık Seçenekler Çubuğu (Dublaj • Altyazı • Kırp) — kalite listesine maksimum alan bırakır
        val hasAudioTracks = media.audioTracks.size > 1 && media.videoFormats.isNotEmpty()
        val hasSubtitles = media.subtitles.isNotEmpty() && media.videoFormats.isNotEmpty()
        var activeOptionPanel by remember(media.originalUrl) { mutableStateOf<String?>(null) }

        if (hasAudioTracks || hasSubtitles || supportsClipping) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (hasAudioTracks) {
                    item(key = "opt_dub") {
                        val expanded = activeOptionPanel == "dub"
                        val isHighlighted = expanded || selectedAudioTrack?.isDefault == false
                        val chipContainer by animateColorAsState(
                            targetValue = if (isHighlighted) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            animationSpec = tween(180),
                            label = "opt_dub_bg"
                        )
                        val chipContent by animateColorAsState(
                            targetValue = if (isHighlighted) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            animationSpec = tween(180),
                            label = "opt_dub_fg"
                        )
                        val dubLabel = selectedAudioTrack?.label?.substringBefore(" (") ?: "Varsayılan"
                        Surface(
                            onClick = {
                                activeOptionPanel = if (expanded) null else "dub"
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = chipContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = if (isHighlighted) chipContent else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Dublaj: $dubLabel",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = chipContent,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = chipContent.copy(alpha = 0.78f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                if (hasSubtitles) {
                    item(key = "opt_sub") {
                        val expanded = activeOptionPanel == "sub"
                        val isHighlighted = expanded || selectedSubtitleLang != null
                        val chipContainer by animateColorAsState(
                            targetValue = if (isHighlighted) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            animationSpec = tween(180),
                            label = "opt_sub_bg"
                        )
                        val chipContent by animateColorAsState(
                            targetValue = if (isHighlighted) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            animationSpec = tween(180),
                            label = "opt_sub_fg"
                        )
                        val subLabel = media.subtitles.firstOrNull { it.langCode == selectedSubtitleLang }?.label ?: "Kapalı"
                        Surface(
                            onClick = {
                                activeOptionPanel = if (expanded) null else "sub"
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = chipContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ClosedCaption,
                                    contentDescription = null,
                                    tint = if (isHighlighted) chipContent else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Altyazı: $subLabel",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = chipContent,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = chipContent.copy(alpha = 0.78f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                if (supportsClipping) {
                    item(key = "opt_clip") {
                        val expanded = activeOptionPanel == "clip"
                        val (activeStart, activeEnd) = resolveClipBounds()
                        val hasActiveClip = activeStart != null && activeEnd != null
                        val highlighted = expanded || hasActiveClip
                        val chipContainer by animateColorAsState(
                            targetValue = if (highlighted) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            animationSpec = tween(180),
                            label = "opt_clip_bg"
                        )
                        val chipContent by animateColorAsState(
                            targetValue = if (highlighted) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            animationSpec = tween(180),
                            label = "opt_clip_fg"
                        )
                        val clipChipLabel = if (hasActiveClip) {
                            val s = FormatUtils.formatDuration(activeStart ?: 0L).ifBlank { "00:00" }
                            val e = FormatUtils.formatDuration(activeEnd ?: totalDuration).ifBlank { "00:00" }
                            "Kırp • $s–$e"
                        } else {
                            "Kırp"
                        }
                        Surface(
                            onClick = {
                                activeOptionPanel = if (expanded) null else "clip"
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = chipContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCut,
                                    contentDescription = null,
                                    tint = if (highlighted) chipContent else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = clipChipLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (hasActiveClip) FontWeight.SemiBold else FontWeight.Medium,
                                    color = chipContent,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = chipContent.copy(alpha = 0.78f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Seçilen tekil panelin açılır içeriği
            AnimatedVisibility(
                visible = activeOptionPanel == "dub" && hasAudioTracks,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    LazyRow(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(media.audioTracks, key = { it.id }) { track ->
                            val isSelected = selectedAudioTrack?.id == track.id
                            val trackBg by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                animationSpec = tween(180),
                                label = "dub_track_bg"
                            )
                            val trackFg by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                animationSpec = tween(180),
                                label = "dub_track_fg"
                            )
                            Surface(
                                onClick = {
                                    selectedAudioTrack = track
                                    activeOptionPanel = null
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = trackBg
                            ) {
                                Text(
                                    text = if (track.isDefault) "${track.label} (Varsayılan)" else track.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = trackFg,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = activeOptionPanel == "sub" && hasSubtitles,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Box(modifier = Modifier.padding(top = 8.dp)) {
                    SubtitleSelectorSection(
                        subtitles = media.subtitles,
                        selectedLang = selectedSubtitleLang,
                        embedSubtitles = embedSubtitles,
                        onSelectLang = { selectedSubtitleLang = it },
                        onEmbedChange = { embedSubtitles = it }
                    )
                }
            }

            AnimatedVisibility(
                visible = activeOptionPanel == "clip" && supportsClipping,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Box(modifier = Modifier.padding(top = 8.dp)) {
                    ClipTrimAccordion(
                        expanded = true,
                        totalDurationSeconds = totalDuration,
                        startText = clipStartText,
                        endText = clipEndText,
                        onToggleExpanded = {
                            activeOptionPanel = null
                        },
                        onStartChange = { clipStartText = it },
                        onEndChange = { clipEndText = it },
                        onReset = {
                            clipStartText = "00:00"
                            clipEndText = FormatUtils.formatDuration(totalDuration).ifBlank { "00:00" }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        // Akıllı Kategori Sekmeleri (yalnızca mevcut kategoriler görünür)
        if (availableTabs.size > 1) {
            CategorySegmentedTabs(
                tabs = availableTabs,
                selectedTab = selectedTab,
                videoCount = media.videoFormats.size,
                audioCount = media.audioFormats.size,
                imageCount = media.imageItems.size,
                onSelect = { selectedTab = it }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Video sekmesi için ayrı FPS ve Yüksek Bit Hızı Seçici Durumu
        val availableFpsBuckets = remember(media.videoFormats) {
            media.videoFormats
                .mapNotNull { fmt ->
                    when {
                        fmt.fps >= 100 -> 120
                        fmt.fps >= 48 -> 60
                        fmt.fps > 0 -> 30
                        else -> null
                    }
                }
                .distinct()
                .sortedDescending()
        }
        val hasHighBitrateFormats = remember(media.videoFormats) {
            media.videoFormats.any { it.isHighBitrateOrPremiumOption() }
        }
        var selectedFpsBucket by remember(media.originalUrl) { mutableStateOf<Int?>(null) }
        var onlyHighBitrate by remember(media.originalUrl) { mutableStateOf(false) }

        val filteredVideoFormats = remember(media.videoFormats, selectedFpsBucket, onlyHighBitrate) {
            media.videoFormats.filter { fmt ->
                val matchesFps = selectedFpsBucket?.let { targetFps ->
                    val bucket = when {
                        fmt.fps >= 100 -> 120
                        fmt.fps >= 48 -> 60
                        fmt.fps > 0 -> 30
                        else -> 30
                    }
                    bucket == targetFps
                } ?: true

                val matchesHighBitrate = !onlyHighBitrate || fmt.isHighBitrateOrPremiumOption()
                matchesFps && matchesHighBitrate
            }
        }

        // Seçili Sekme İçeriği (Akıcı Geçiş Animasyonu ile)
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                val forward = availableTabs.indexOf(targetState) >= availableTabs.indexOf(initialState)
                val slideOffset = { fullWidth: Int -> if (forward) fullWidth / 10 else -fullWidth / 10 }
                val exitOffset = { fullWidth: Int -> if (forward) -fullWidth / 10 else fullWidth / 10 }
                (slideInHorizontally(tween(220), slideOffset) + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(160), exitOffset) + fadeOut(tween(150)))
            },
            label = "sheet_tab_content"
        ) { tab ->
            when (tab) {
                MediaCategory.VIDEO -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                    ) {
                        if (availableFpsBuckets.isNotEmpty() || hasHighBitrateFormats) {
                            FpsFilterBar(
                                fpsBuckets = availableFpsBuckets,
                                selectedFps = selectedFpsBucket,
                                hasHighBitrate = hasHighBitrateFormats,
                                onlyHighBitrate = onlyHighBitrate,
                                onSelectFps = { selectedFpsBucket = it },
                                onToggleHighBitrate = { onlyHighBitrate = !onlyHighBitrate },
                                onResetFilters = {
                                    selectedFpsBucket = null
                                    onlyHighBitrate = false
                                }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                        FormatOptionList(
                            options = filteredVideoFormats,
                            emptyText = if (onlyHighBitrate) {
                                "Seçilen filtreler için yüksek bit hızlı video formatı bulunamadı."
                            } else {
                                "Seçilen FPS için video formatı bulunamadı."
                            },
                            onSelectFormat = { dispatchFormat(it) }
                        )
                    }
                }

                MediaCategory.AUDIO -> {
                    FormatOptionList(
                        options = media.audioFormats,
                        emptyText = "Bu içerik için ses formatı bulunamadı.",
                        onSelectFormat = { dispatchFormat(it) }
                    )
                }

                MediaCategory.IMAGE -> {
                    ImageGridSection(
                        images = media.imageItems,
                        onSelectImage = onSelectImage,
                        onDownloadAll = onDownloadAllImages
                    )
                }
            }
        }
    }
}

@Composable
private fun DuplicateWarningBanner(
    onOpen: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AmberWarning.copy(alpha = 0.14f),
        border = BorderStroke(0.8.dp, AmberWarning.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = AmberWarning,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = "Bu medya zaten kütüphanende var",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            TextButton(
                onClick = onOpen,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = AmberWarning,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Aç",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = AmberWarning
                )
            }
        }
    }
}

@Composable
private fun QuickDownloadActionRow(
    bestVideo: MediaFormatOption?,
    bestAudio: MediaFormatOption?,
    onQuickVideo: () -> Unit,
    onQuickAudio: () -> Unit
) {
    val videoBadge = remember(bestVideo) {
        when {
            bestVideo == null -> ""
            bestVideo.resolutionHeight >= 2160 -> "4K"
            bestVideo.resolutionHeight >= 1440 -> "2K"
            bestVideo.resolutionHeight > 0 -> "${bestVideo.resolutionHeight}p"
            else -> bestVideo.extension.uppercase(Locale.ROOT)
        }
    }
    val audioBadge = remember(bestAudio) {
        bestAudio?.extension?.uppercase(Locale.ROOT).orEmpty()
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (bestVideo != null) {
            Button(
                onClick = onQuickVideo,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .bounceClick(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (videoBadge.isNotBlank()) "Hızlı $videoBadge" else "Hızlı Video",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (bestAudio != null) {
            Surface(
                onClick = onQuickAudio,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .bounceClick(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (audioBadge.isNotBlank()) "Hızlı $audioBadge" else "Hızlı Ses",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ClipTrimAccordion(
    expanded: Boolean,
    totalDurationSeconds: Long,
    startText: String,
    endText: String,
    onToggleExpanded: () -> Unit,
    onStartChange: (String) -> Unit,
    onEndChange: (String) -> Unit,
    onReset: () -> Unit
) {
    val totalFormatted = remember(totalDurationSeconds) {
        FormatUtils.formatDuration(totalDurationSeconds)
    }
    val clipErrorMessage = remember(startText, endText, totalDurationSeconds) {
        val parsedStart = parseTimeToSeconds(startText)
        val parsedEnd = parseTimeToSeconds(endText)
        when {
            parsedStart == null || parsedEnd == null ->
                "Geçersiz zaman formatı (mm:ss veya saniye)"
            parsedStart.coerceIn(0L, totalDurationSeconds) >= parsedEnd.coerceIn(0L, totalDurationSeconds) ->
                "Bitiş süresi başlangıçtan büyük olmalıdır"
            else -> null
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpanded)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCut,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Kırp (Başlangıç – Bitiş)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Daralt" else "Genişlet",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(180)) + expandVertically(),
                exit = fadeOut(tween(140)) + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = startText,
                            onValueChange = onStartChange,
                            label = { Text("Başlangıç") },
                            placeholder = { Text("00:00") },
                            singleLine = true,
                            isError = clipErrorMessage != null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )
                        OutlinedTextField(
                            value = endText,
                            onValueChange = onEndChange,
                            label = { Text("Bitiş") },
                            placeholder = { Text(totalFormatted) },
                            singleLine = true,
                            isError = clipErrorMessage != null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )
                    }

                    if (clipErrorMessage != null) {
                        Text(
                            text = clipErrorMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Toplam süre: $totalFormatted (mm:ss veya saniye)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = onReset,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Sıfırla",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubtitleSelectorSection(
    subtitles: List<SubtitleOption>,
    selectedLang: String?,
    embedSubtitles: Boolean,
    onSelectLang: (String?) -> Unit,
    onEmbedChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ClosedCaption,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = "Altyazı",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "sub_none") {
                FilterChip(
                    selected = selectedLang == null,
                    onClick = { onSelectLang(null) },
                    modifier = Modifier.bounceClick(pressedScale = 0.94f),
                    label = {
                        Text(
                            text = "Altyazı Yok",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }

            items(
                items = subtitles,
                key = { "${it.langCode}_${it.isAutoGenerated}" }
            ) { sub ->
                val isSelected = selectedLang == sub.langCode
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectLang(sub.langCode) },
                    modifier = Modifier.bounceClick(pressedScale = 0.94f),
                    label = {
                        val suffix = if (sub.isAutoGenerated) " (Oto)" else ""
                        Text(
                            text = "${sub.label}$suffix",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        AnimatedVisibility(
            visible = selectedLang != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEmbedChange(!embedSubtitles) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Videoya Göm",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    UlgenSwitch(
                        checked = embedSubtitles,
                        onCheckedChange = onEmbedChange
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaylistSelectionSection(
    entries: List<PlaylistEntry>,
    onDownloadSelected: (List<PlaylistEntry>, Boolean) -> Unit
) {
    var selectedIds by remember(entries) {
        mutableStateOf(entries.map { it.id }.toSet())
    }
    val selectedEntries = remember(entries, selectedIds) {
        entries.filter { it.id in selectedIds }
    }
    val allSelected = selectedIds.size == entries.size

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlaylistPlay,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Oynatma Listesi (${entries.size} Öğe)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            TextButton(
                onClick = {
                    selectedIds = if (allSelected) emptySet() else entries.map { it.id }.toSet()
                }
            ) {
                Text(
                    text = if (allSelected) "Temizle" else "Tümünü Seç",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 300.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = entries,
                key = { it.id }
            ) { entry ->
                val checked = entry.id in selectedIds
                val cardBg by animateColorAsState(
                    targetValue = if (checked) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    animationSpec = tween(180),
                    label = "playlist_item_bg"
                )
                Surface(
                    onClick = {
                        selectedIds = if (checked) {
                            selectedIds - entry.id
                        } else {
                            selectedIds + entry.id
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = cardBg
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                selectedIds = if (isChecked) {
                                    selectedIds + entry.id
                                } else {
                                    selectedIds - entry.id
                                }
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.primary
                            )
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Box(
                            modifier = Modifier
                                .size(width = 58.dp, height = 42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!entry.thumbnailUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = entry.thumbnailUrl,
                                    contentDescription = entry.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Videocam,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subLine = buildList {
                                entry.author?.takeIf { it.isNotBlank() }?.let { add(it) }
                                FormatUtils.formatDuration(entry.durationSeconds)
                                    .takeIf { it.isNotBlank() }
                                    ?.let { add(it) }
                            }.joinToString(" • ")
                            if (subLine.isNotBlank()) {
                                Text(
                                    text = subLine,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        val count = selectedEntries.size
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { onDownloadSelected(selectedEntries, false) },
                enabled = count > 0,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text(
                    text = "Seçilenleri Video İndir ($count)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OutlinedButton(
                onClick = { onDownloadSelected(selectedEntries, true) },
                enabled = count > 0,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (count > 0) MaterialTheme.colorScheme.outline
                    else MaterialTheme.colorScheme.outlineVariant
                ),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text(
                    text = "Seçilenleri MP3 İndir ($count)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MediaSummaryHeader(
    media: ExtractedMedia,
    onPreviewClick: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val durationText = remember(media.durationSeconds) {
        FormatUtils.formatDuration(media.durationSeconds)
    }
    val metaLine = remember(media.author, durationText) {
        listOfNotNull(
            media.author?.takeIf { it.isNotBlank() },
            durationText.takeIf { it.isNotBlank() }
        ).joinToString(" · ")
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!media.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = media.thumbnailUrl,
                    contentDescription = media.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            // Medya okunabilirliği için dikey karartma katmanı
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            // Üst Satır: Platform Rozeti + Kapat
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlatformBadge(platform = media.platform)
                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.56f),
                    modifier = Modifier
                        .size(32.dp)
                        .bounceClick(pressedScale = 0.90f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Kapat",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Ortada İndirmeden Önizle Play Kapsülü
            if (onPreviewClick != null) {
                Surface(
                    onClick = onPreviewClick,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 24.dp)
                        .size(46.dp)
                        .bounceClick(pressedScale = 0.90f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "İndirmeden Önizle",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // Alt Kısım: Başlık + Yazar / Süre
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = media.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (metaLine.isNotBlank()) {
                    Text(
                        text = metaLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CategorySegmentedTabs(
    tabs: List<MediaCategory>,
    selectedTab: MediaCategory,
    videoCount: Int,
    audioCount: Int,
    imageCount: Int,
    onSelect: (MediaCategory) -> Unit
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEach { category ->
                val isSelected = category == selectedTab
                val (label, icon) = when (category) {
                    MediaCategory.VIDEO -> "Video ($videoCount)" to Icons.Rounded.Videocam
                    MediaCategory.AUDIO -> "Ses ($audioCount)" to Icons.Rounded.MusicNote
                    MediaCategory.IMAGE -> "Görsel ($imageCount)" to Icons.Rounded.Image
                }

                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = tween(200),
                    label = "category_tab_bg"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(200),
                    label = "category_tab_fg"
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .bounceClick(pressedScale = 0.95f)
                        .clip(CircleShape)
                        .background(containerColor)
                        .clickable { onSelect(category) }
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = contentColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Video sekmesi için ayrı, animasyonlu FPS ve yüksek bit hızı filtreleme çubuğu.
 */
@Composable
private fun FpsFilterBar(
    fpsBuckets: List<Int>,
    selectedFps: Int?,
    hasHighBitrate: Boolean,
    onlyHighBitrate: Boolean,
    onSelectFps: (Int?) -> Unit,
    onToggleHighBitrate: () -> Unit,
    onResetFilters: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Filtre:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item(key = "fps_all") {
                val isSelected = selectedFps == null && !onlyHighBitrate
                val chipBg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    animationSpec = tween(180),
                    label = "fps_all_bg"
                )
                val chipFg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(180),
                    label = "fps_all_fg"
                )
                Surface(
                    onClick = onResetFilters,
                    modifier = Modifier.bounceClick(),
                    shape = RoundedCornerShape(10.dp),
                    color = chipBg
                ) {
                    Text(
                        text = "Tümü",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = chipFg,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (hasHighBitrate) {
                item(key = "high_bitrate") {
                    val chipBg by animateColorAsState(
                        targetValue = if (onlyHighBitrate) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        animationSpec = tween(180),
                        label = "high_bitrate_bg"
                    )
                    val chipFg by animateColorAsState(
                        targetValue = if (onlyHighBitrate) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(180),
                        label = "high_bitrate_fg"
                    )
                    Surface(
                        onClick = onToggleHighBitrate,
                        modifier = Modifier.bounceClick(),
                        shape = RoundedCornerShape(10.dp),
                        color = chipBg
                    ) {
                        Text(
                            text = "Yüksek Bit Hızı",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (onlyHighBitrate) FontWeight.Bold else FontWeight.Medium,
                            color = chipFg,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            items(
                items = fpsBuckets,
                key = { "fps_$it" }
            ) { fps ->
                val isSelected = selectedFps == fps
                val chipBg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    animationSpec = tween(180),
                    label = "fps_chip_bg"
                )
                val chipFg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(180),
                    label = "fps_chip_fg"
                )
                Surface(
                    onClick = { onSelectFps(if (isSelected) null else fps) },
                    modifier = Modifier.bounceClick(),
                    shape = RoundedCornerShape(10.dp),
                    color = chipBg
                ) {
                    Text(
                        text = "$fps FPS",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = chipFg,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FormatOptionList(
    options: List<MediaFormatOption>,
    emptyText: String,
    onSelectFormat: (MediaFormatOption) -> Unit
) {
    if (options.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    var selectedOptionId by remember(options) {
        mutableStateOf(
            options.firstOrNull { it.resolutionHeight == 720 || it.resolutionHeight == 1080 }?.id
                ?: options.firstOrNull()?.id
        )
    }
    val selectedOption = remember(options, selectedOptionId) {
        options.firstOrNull { it.id == selectedOptionId } ?: options.first()
    }
    val rows = remember(options) { options.chunked(2) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rows.forEach { rowOptions ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowOptions.forEach { option ->
                        val isSelected = option.id == selectedOption.id
                        FormatGridCard(
                            option = option,
                            selected = isSelected,
                            onClick = {
                                if (isSelected) {
                                    onSelectFormat(option)
                                } else {
                                    selectedOptionId = option.id
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowOptions.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        val ctaLabel = remember(selectedOption) {
            val resBadge = when {
                selectedOption.category == MediaCategory.AUDIO -> {
                    val ext = selectedOption.extension.uppercase(Locale.ROOT).ifBlank { "SES" }
                    if (selectedOption.bitrateKbps > 0) "$ext ${selectedOption.bitrateKbps} kbps" else ext
                }
                selectedOption.resolutionHeight >= 2160 -> "4K"
                selectedOption.resolutionHeight >= 1440 -> "2K"
                selectedOption.resolutionHeight > 0 -> "${selectedOption.resolutionHeight}p"
                else -> selectedOption.extension.uppercase(Locale.ROOT)
            }
            "$resBadge Olarak İndir"
        }

        Button(
            onClick = { onSelectFormat(selectedOption) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .bounceClick(pressedScale = 0.97f),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.Download,
                contentDescription = null,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            AnimatedContent(
                targetState = ctaLabel,
                transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(110)) },
                label = "format_cta_label"
            ) { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun FormatGridCard(
    option: MediaFormatOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeText = remember(option) {
        when {
            option.category == MediaCategory.AUDIO -> {
                val ext = option.extension.uppercase(Locale.ROOT).ifBlank { "SES" }
                when {
                    option.bitrateKbps > 0 -> "$ext · ${option.bitrateKbps}k"
                    option.label.contains("•") -> option.label.replace(" • ", " · ").trim()
                    else -> option.label.trim().ifBlank { ext }
                }
            }
            option.resolutionHeight >= 2160 -> "4K 2160p"
            option.resolutionHeight >= 1440 -> "2K 1440p"
            option.resolutionHeight > 0 -> "${option.resolutionHeight}p"
            else -> option.extension.uppercase(Locale.ROOT)
        }
    }
    val secondaryMeta = remember(option) {
        val sizeStr = FormatUtils.formatBytes(option.fileSizeBytes).takeIf { it.isNotBlank() }
        val extra = when {
            option.category == MediaCategory.AUDIO -> {
                val extUpper = option.extension.uppercase(Locale.ROOT)
                when {
                    extUpper == "FLAC" || extUpper == "WAV" -> "Kayıpsız"
                    option.bitrateKbps >= 256 -> "En İyi"
                    option.bitrateKbps >= 160 -> "Dengeli"
                    option.bitrateKbps > 0 -> "Hafif"
                    else -> extUpper.ifBlank { "Ses" }
                }
            }
            option.fps >= 48 -> "${option.fps} FPS"
            !option.videoCodec.isNullOrBlank() -> option.videoCodec
            else -> option.extension.uppercase(Locale.ROOT)
        }
        listOfNotNull(sizeStr, extra).joinToString(" · ").ifBlank { option.sublabel }
    }

    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = tween(200),
        label = "format_card_bg"
    )
    val titleColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(200),
        label = "format_card_title"
    )
    val metaColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(200),
        label = "format_card_meta"
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = 68.dp)
            .bounceClick(pressedScale = 0.95f),
        shape = RoundedCornerShape(16.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = badgeText,
                    style = if (option.category == MediaCategory.AUDIO) {
                        MaterialTheme.typography.titleSmall
                    } else {
                        MaterialTheme.typography.titleMedium
                    },
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (option.isHdrOrHighBit && option.category == MediaCategory.VIDEO) {
                    Text(
                        text = if (option.fps >= 48) "${option.fps}f" else "HD",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = metaColor
                    )
                }
            }
            Text(
                text = secondaryMeta,
                style = MaterialTheme.typography.labelMedium,
                color = metaColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FormatOptionCard(
    option: MediaFormatOption,
    onClick: () -> Unit
) {
    val badgeText = remember(option) {
        when {
            option.category == MediaCategory.AUDIO -> option.extension.uppercase(Locale.ROOT)
            option.resolutionHeight >= 2160 -> "4K"
            option.resolutionHeight >= 1440 -> "2K"
            option.resolutionHeight > 0 -> "${option.resolutionHeight}p"
            else -> option.extension.uppercase(Locale.ROOT)
        }
    }

    val isHighQuality = option.resolutionHeight >= 1080 ||
        option.bitrateKbps >= 256 ||
        option.isHdrOrHighBit
    val formattedSize = remember(option.fileSizeBytes) {
        FormatUtils.formatBytes(option.fileSizeBytes)
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.bounceClick(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Kalite Rozeti
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isHighQuality) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isHighQuality) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    }
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                // Başlıkta zaten FPS seçici ve rozet olduğu için temiz çözünürlük göster
                val cleanTitle = remember(option.label) {
                    option.label.substringBefore(" • ").trim()
                }
                Text(
                    text = cleanTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                val detailLine = buildList {
                    add(option.extension.uppercase(Locale.ROOT))
                    if (option.sublabel.isNotBlank()) add(option.sublabel)
                    if (formattedSize.isNotBlank() && !option.sublabel.contains(formattedSize)) {
                        add(formattedSize)
                    }
                }.distinct().joinToString(" • ")

                Text(
                    text = detailLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (option.badgeTags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        option.badgeTags.forEach { tag ->
                            FormatBadgePill(tag = tag)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = "İndir",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun FormatBadgePill(tag: String) {
    val lower = tag.lowercase(Locale.ROOT)
    val (bgColor, textColor) = when {
        lower.contains("hdr") || lower.contains("10-bit") ->
            MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer

        isHighBitrateTag(lower) ->
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer

        lower.contains("120 fps") || lower.contains("60 fps") || lower.contains("50 fps") || lower.contains("fps") ->
            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer

        lower.contains("ffmpeg") ->
            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer

        else ->
            MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor
    ) {
        Text(
            text = tag,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun ImageGridSection(
    images: List<ImageItem>,
    onSelectImage: (ImageItem) -> Unit,
    onDownloadAll: () -> Unit
) {
    if (images.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "İndirilebilir görsel bulunamadı.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (images.size > 1) {
            Button(
                onClick = onDownloadAll,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Collections,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Tümünü İndir (${images.size} Görsel)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = images,
                key = { it.id }
            ) { image ->
                ImageOptionCard(
                    image = image,
                    onClick = { onSelectImage(image) }
                )
            }
        }
    }
}

@Composable
private fun ImageOptionCard(
    image: ImageItem,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.bounceClick(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.15f)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                AsyncImage(
                    model = image.url,
                    contentDescription = image.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.72f)
                ) {
                    Text(
                        text = image.extension.uppercase(Locale.ROOT),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = image.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (image.width != null && image.height != null) {
                    Text(
                        text = "${image.width} × ${image.height}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "İndir",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

/**
 * Platform adına ve rengine göre şık rozet bileşeni.
 */
@Composable
fun PlatformBadge(
    platform: PlatformType,
    modifier: Modifier = Modifier
) {
    val accentColor = remember(platform) { Color(platform.badgeColorHex) }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = accentColor.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Text(
                text = platform.displayName,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * `mm:ss`, `hh:mm:ss` veya düz saniye metnini saniye değerine çevirir.
 */
private fun parseTimeToSeconds(raw: String): Long? {
    val clean = raw.trim()
    if (clean.isEmpty()) return null
    val parts = clean.split(':')
    return when (parts.size) {
        1 -> parts[0].toLongOrNull()?.coerceAtLeast(0L)
        2 -> {
            val mins = parts[0].toLongOrNull() ?: return null
            val secs = parts[1].toLongOrNull() ?: return null
            if (mins < 0 || secs < 0) null else mins * 60L + secs
        }
        3 -> {
            val hours = parts[0].toLongOrNull() ?: return null
            val mins = parts[1].toLongOrNull() ?: return null
            val secs = parts[2].toLongOrNull() ?: return null
            if (hours < 0 || mins < 0 || secs < 0) null else hours * 3600L + mins * 60L + secs
        }
        else -> null
    }
}

private fun isHighBitrateTag(tagOrLower: String): Boolean {
    val lower = tagOrLower.lowercase(Locale.ROOT)
    return lower.contains("yüksek bitrate") ||
        lower.contains("high bitrate") ||
        lower.contains("yüksek bit") ||
        lower.contains("gelişmiş bit") ||
        lower.contains("premium")
}

private fun MediaFormatOption.isHighBitrateOrPremiumOption(): Boolean {
    return badgeTags.any { isHighBitrateTag(it) }
}
