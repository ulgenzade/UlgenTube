package com.ulgentube.app.ui.screens

import android.content.ClipboardManager
import android.content.Context
import android.view.ViewTreeObserver
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ulgentube.app.EngineInitState
import com.ulgentube.app.R
import com.ulgentube.app.domain.model.AppSettings
import com.ulgentube.app.domain.model.DownloadStatus
import com.ulgentube.app.domain.model.DownloadTask
import com.ulgentube.app.domain.model.FollowedChannel
import com.ulgentube.app.domain.model.MediaCategory
import com.ulgentube.app.domain.model.PlatformType
import com.ulgentube.app.player.MiniPlayerState
import com.ulgentube.app.ui.components.DownloadItemCard
import com.ulgentube.app.ui.components.PlatformBadge
import com.ulgentube.app.ui.components.TaskThumbnailImage
import com.ulgentube.app.ui.components.bounceClick
import com.ulgentube.app.ui.components.staggeredEntrance
import com.ulgentube.app.ui.theme.AmberWarning
import com.ulgentube.app.ui.theme.EmeraldSuccess
import com.ulgentube.app.util.FormatUtils
import com.ulgentube.app.util.UrlSanitizer

private val SUPPORTED_PLATFORMS = listOf(
    PlatformType.YOUTUBE,
    PlatformType.KICK,
    PlatformType.TWITCH,
    PlatformType.INSTAGRAM,
    PlatformType.TIKTOK,
    PlatformType.TWITTER_X,
    PlatformType.FACEBOOK,
    PlatformType.REDDIT,
    PlatformType.PINTEREST,
    PlatformType.SOUNDCLOUD,
    PlatformType.VIMEO
)

@Composable
fun HomeScreen(
    urlInput: String,
    downloads: List<DownloadTask>,
    settings: AppSettings,
    engineState: EngineInitState,
    miniPlayerState: MiniPlayerState,
    onUrlInputChange: (String) -> Unit,
    onClearUrl: () -> Unit,
    onAnalyzeUrl: (String) -> Unit,
    onBatchDownloadUrls: (List<String>, Boolean) -> Unit,
    onRetryEngineInit: () -> Unit,
    onViewAllDownloads: () -> Unit,
    onCancelDownload: (String) -> Unit,
    onRetryDownload: (String) -> Unit,
    onDeleteDownload: (String, Boolean) -> Unit,
    onPlayAudio: (DownloadTask) -> Unit,
    onPreviewMedia: (DownloadTask) -> Unit,
    followedChannels: List<FollowedChannel> = emptyList(),
    isCheckingChannels: Boolean = false,
    onFollowChannel: (String, Boolean) -> Unit = { _, _ -> },
    onUnfollowChannel: (String) -> Unit = {},
    onToggleChannelAutoDownload: (String, Boolean) -> Unit = { _, _ -> },
    onCheckFollowedChannels: () -> Unit = {},
    onToggleFavorite: ((String) -> Unit)? = null,
    onToggleVault: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var detectedClipboardUrl by remember { mutableStateOf<String?>(null) }
    var dismissedClipboardUrl by remember { mutableStateOf<String?>(null) }
    var pendingDeleteTaskId by remember { mutableStateOf<String?>(null) }
    var showFollowChannelDialog by remember { mutableStateOf(false) }
    var showChannelsPanel by remember { mutableStateOf(false) }

    val extractedBatchUrls = remember(urlInput) {
        UrlSanitizer.extractAllValidUrls(urlInput)
    }

    fun checkClipboard() {
        if (!settings.autoDetectClipboard) {
            detectedClipboardUrl = null
            return
        }
        val clipUrl = readClipboardUrl(context)
        detectedClipboardUrl = if (clipUrl != null && clipUrl != dismissedClipboardUrl) {
            clipUrl
        } else {
            null
        }
    }

    LaunchedEffect(settings.autoDetectClipboard) {
        checkClipboard()
    }

    val view = LocalView.current
    DisposableEffect(lifecycleOwner, view, settings.autoDetectClipboard) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                checkClipboard()
            }
        }
        val focusListener = ViewTreeObserver.OnWindowFocusChangeListener { hasFocus ->
            if (hasFocus) {
                checkClipboard()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        view.viewTreeObserver.addOnWindowFocusChangeListener(focusListener)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (view.viewTreeObserver.isAlive) {
                view.viewTreeObserver.removeOnWindowFocusChangeListener(focusListener)
            }
        }
    }

    val recentDownloads = remember(downloads) {
        downloads.filter { !it.isInVault }.take(6)
    }
    val activeOrFailedRecent = remember(downloads) {
        downloads.filter { !it.isInVault && it.status != DownloadStatus.COMPLETED }.take(2)
    }
    val completedRecent = remember(downloads) {
        downloads.filter { !it.isInVault && it.status == DownloadStatus.COMPLETED }.take(6)
    }
    val visibleDownloadCount = remember(downloads) {
        downloads.count { !it.isInVault }
    }
    val activeDownloadCount = remember(downloads) {
        downloads.count {
            it.status == DownloadStatus.QUEUED ||
                it.status == DownloadStatus.DOWNLOADING ||
                it.status == DownloadStatus.MERGING
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Üst Marka Başlığı & Motor Durumu
        item(key = "header") {
            HomeBrandHeader(
                engineState = engineState,
                onRetryEngineInit = onRetryEngineInit
            )
        }

        // Pano Link Algılama Kartı
        item(key = "clipboard_banner") {
            AnimatedVisibility(
                visible = detectedClipboardUrl != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val clipUrl = detectedClipboardUrl
                if (clipUrl != null) {
                    ClipboardDetectedCard(
                        url = clipUrl,
                        onAnalyze = {
                            dismissedClipboardUrl = clipUrl
                            detectedClipboardUrl = null
                            onAnalyzeUrl(clipUrl)
                        },
                        onDismiss = {
                            dismissedClipboardUrl = clipUrl
                            detectedClipboardUrl = null
                        }
                    )
                }
            }
        }

        // Akıllı URL Giriş Kartı
        item(key = "url_input_card") {
            UrlInputHeroCard(
                urlInput = urlInput,
                batchUrls = extractedBatchUrls,
                onUrlInputChange = onUrlInputChange,
                onClear = onClearUrl,
                onPaste = {
                    val pasted = readClipboardRaw(context)
                    if (!pasted.isNullOrBlank()) {
                        onUrlInputChange(pasted)
                    }
                },
                onAnalyze = {
                    keyboardController?.hide()
                    val target = urlInput.trim().ifBlank { readClipboardUrl(context).orEmpty() }
                    if (target.isNotBlank()) {
                        if (urlInput.isBlank()) onUrlInputChange(target)
                        onAnalyzeUrl(target)
                    }
                },
                onBatchDownload = { audioOnly ->
                    keyboardController?.hide()
                    onBatchDownloadUrls(extractedBatchUrls, audioOnly)
                }
            )
        }

        // 2 Sütunlu Bento Özet Kartları (Kütüphane & Takip Edilen Kanallar)
        item(key = "home_bento_summary") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = onViewAllDownloads,
                    modifier = Modifier
                        .weight(1f)
                        .staggeredEntrance(0)
                        .bounceClick(pressedScale = 0.96f),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "İndirmeler",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = Icons.Rounded.VideoLibrary,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = if (visibleDownloadCount > 0) "$visibleDownloadCount Medya" else "Boş",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        Text(
                            text = if (activeDownloadCount > 0) {
                                "$activeDownloadCount aktif indirme"
                            } else {
                                "Kütüphaneyi aç"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (activeDownloadCount > 0) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    onClick = { showChannelsPanel = !showChannelsPanel },
                    modifier = Modifier
                        .weight(1f)
                        .staggeredEntrance(1)
                        .bounceClick(pressedScale = 0.96f),
                    shape = RoundedCornerShape(18.dp),
                    color = if (showChannelsPanel) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Kanallar",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = Icons.Rounded.Subscriptions,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = if (followedChannels.isNotEmpty()) "${followedChannels.size} Takip" else "Kanal Ekle",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        Text(
                            text = if (showChannelsPanel) "Listeyi gizle" else "Takip & otomatik indir",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Takip Edilen Kanallar Bölümü (Açılır Panel)
        item(key = "followed_channels_section") {
            AnimatedVisibility(
                visible = showChannelsPanel,
                enter = fadeIn(tween(200)) + expandVertically(),
                exit = fadeOut(tween(150)) + shrinkVertically()
            ) {
                FollowedChannelsCard(
                    channels = followedChannels,
                    isChecking = isCheckingChannels,
                    onAddClick = { showFollowChannelDialog = true },
                    onCheckNow = onCheckFollowedChannels,
                    onToggleAutoDownload = onToggleChannelAutoDownload,
                    onUnfollow = onUnfollowChannel,
                    onAnalyzeLatest = { channel ->
                        val targetUrl = if (!channel.lastKnownVideoId.isNullOrBlank() &&
                            channel.platform == PlatformType.YOUTUBE
                        ) {
                            "https://www.youtube.com/watch?v=${channel.lastKnownVideoId}"
                        } else {
                            channel.url
                        }
                        onAnalyzeUrl(targetUrl)
                    }
                )
            }
        }

        // Nasıl Kullanılır İpucu Kartı (Yalnızca henüz indirme yoksa görünür)
        if (recentDownloads.isEmpty()) {
            item(key = "how_to_use") {
                HowToUseTipCard()
            }
        }

        // Son İndirilenler — Aktifler için canlı kart, tamamlananlar için Yatay Büyük Medya Carousel
        if (activeOrFailedRecent.isNotEmpty() || completedRecent.isNotEmpty()) {
            item(key = "recent_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Son İndirilenler",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = onViewAllDownloads) {
                        Text(
                            text = "Tümünü Gör",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (completedRecent.isNotEmpty()) {
                item(key = "recent_media_carousel") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = completedRecent,
                            key = { "carousel_${it.id}" }
                        ) { task ->
                            val isPlayingHere = miniPlayerState.currentTask?.id == task.id &&
                                miniPlayerState.isPlaying
                            RecentMediaCarouselCard(
                                task = task,
                                isPlayingInMiniPlayer = isPlayingHere,
                                onPrimaryClick = {
                                    when (task.category) {
                                        MediaCategory.AUDIO -> onPlayAudio(task)
                                        MediaCategory.VIDEO, MediaCategory.IMAGE -> onPreviewMedia(task)
                                    }
                                },
                                onLongPress = { pendingDeleteTaskId = task.id }
                            )
                        }
                    }
                }
            }

            items(
                items = activeOrFailedRecent,
                key = { "recent_active_${it.id}" }
            ) { task ->
                val isPlayingHere = miniPlayerState.currentTask?.id == task.id &&
                    miniPlayerState.isPlaying
                DownloadItemCard(
                    task = task,
                    onCancel = onCancelDownload,
                    onRetry = onRetryDownload,
                    onDelete = { pendingDeleteTaskId = it },
                    onOpen = { openDownloadedFile(context, it) },
                    onShare = { shareDownloadedFile(context, it) },
                    isPlayingInMiniPlayer = isPlayingHere,
                    onPlayAudio = onPlayAudio,
                    onPreviewMedia = onPreviewMedia,
                    onToggleFavorite = onToggleFavorite,
                    onToggleVault = onToggleVault,
                    modifier = Modifier.animateItem()
                )
            }
        }

        // Desteklenen Platformlar Şeridi (Alt Özet)
        item(key = "supported_platforms") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Desteklenen Platformlar",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = SUPPORTED_PLATFORMS,
                        key = { it.name }
                    ) { platform ->
                        PlatformBadge(platform = platform)
                    }
                }
            }
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    val targetDeleteId = pendingDeleteTaskId
    if (targetDeleteId != null) {
        DeleteDownloadConfirmDialog(
            onDeleteWithFile = {
                pendingDeleteTaskId = null
                onDeleteDownload(targetDeleteId, true)
            },
            onDeleteHistoryOnly = {
                pendingDeleteTaskId = null
                onDeleteDownload(targetDeleteId, false)
            },
            onDismiss = { pendingDeleteTaskId = null }
        )
    }

    if (showFollowChannelDialog) {
        FollowChannelDialog(
            onConfirm = { input, autoDownload ->
                showFollowChannelDialog = false
                onFollowChannel(input, autoDownload)
            },
            onDismiss = { showFollowChannelDialog = false }
        )
    }
}

@Composable
private fun HomeBrandHeader(
    engineState: EngineInitState,
    onRetryEngineInit: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_ulgentube_logo),
                contentDescription = "UlgenTube Logosu",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Column {
                Text(
                    text = "UlgenTube",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Reklamsız medya indirici",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        EngineStatusChip(
            engineState = engineState,
            onRetry = onRetryEngineInit
        )
    }
}

@Composable
private fun EngineStatusChip(
    engineState: EngineInitState,
    onRetry: () -> Unit
) {
    AnimatedContent(
        targetState = engineState,
        transitionSpec = {
            fadeIn(tween(220)) togetherWith fadeOut(tween(150))
        },
        label = "engine_status_chip"
    ) { state ->
        when (state) {
            is EngineInitState.Ready -> {
                Surface(
                    shape = CircleShape,
                    color = EmeraldSuccess.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(EmeraldSuccess)
                        )
                        Text(
                            text = if (state.aria2cReady) "Hazır" else "Motor Hazır",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = EmeraldSuccess
                        )
                    }
                }
            }

            is EngineInitState.Initializing, EngineInitState.Idle -> {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmberWarning.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(12.dp),
                            strokeWidth = 2.dp,
                            color = AmberWarning
                        )
                        Text(
                            text = "Hazırlanıyor",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberWarning
                        )
                    }
                }
            }

            is EngineInitState.Error -> {
                Surface(
                    onClick = onRetry,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Tekrar Başlat",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClipboardDetectedCard(
    url: String,
    onAnalyze: () -> Unit,
    onDismiss: () -> Unit
) {
    val platform = remember(url) { UrlSanitizer.detectPlatform(url) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Panoda bağlantı algılandı",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Kapat",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlatformBadge(platform = platform)
                Text(
                    text = url,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = onAnalyze,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .bounceClick(pressedScale = 0.96f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = "Analiz Et",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun UrlInputHeroCard(
    urlInput: String,
    batchUrls: List<String>,
    onUrlInputChange: (String) -> Unit,
    onClear: () -> Unit,
    onPaste: () -> Unit,
    onAnalyze: () -> Unit,
    onBatchDownload: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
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
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Video, Müzik veya Fotoğraf İndir",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Konsept C Kapsül Giriş Çubuğu
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Link,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (urlInput.isEmpty()) {
                            Text(
                                text = "Bağlantıyı buraya yapıştır...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = urlInput,
                            onValueChange = onUrlInputChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(onGo = { onAnalyze() }),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (urlInput.isNotBlank()) {
                        IconButton(
                            onClick = onClear,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Temizle",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Çoklu Link (Batch URL) Hızlı Çubuğu
            AnimatedVisibility(
                visible = batchUrls.size > 1,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${batchUrls.size} Bağlantıyı Toplu İndir (Video / MP3)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onBatchDownload(false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .bounceClick(pressedScale = 0.96f),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Videocam,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(5.dp))
                                Text(
                                    text = "Toplu Video",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            OutlinedButton(
                                onClick = { onBatchDownload(true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .bounceClick(pressedScale = 0.96f),
                                shape = CircleShape,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(5.dp))
                                Text(
                                    text = "Toplu MP3",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Konsept C Çift Kapsül Aksiyon Satırı
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onAnalyze,
                    modifier = Modifier
                        .weight(1.35f)
                        .height(48.dp)
                        .bounceClick(pressedScale = 0.96f),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Seçenekleri Aç",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    onClick = { if (urlInput.isNotBlank()) onClear() else onPaste() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .bounceClick(pressedScale = 0.96f),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AnimatedContent(
                            targetState = urlInput.isNotBlank(),
                            transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(110)) },
                            label = "hero_secondary_action"
                        ) { hasText ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Icon(
                                    imageVector = if (hasText) Icons.Rounded.Close else Icons.Rounded.ContentPaste,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (hasText) "Temizle" else "Yapıştır",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FollowedChannelsCard(
    channels: List<FollowedChannel>,
    isChecking: Boolean,
    onAddClick: () -> Unit,
    onCheckNow: () -> Unit,
    onToggleAutoDownload: (String, Boolean) -> Unit,
    onUnfollow: (String) -> Unit,
    onAnalyzeLatest: (FollowedChannel) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Subscriptions,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = "Takip Edilen Kanallar",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (channels.isNotEmpty()) {
                        TextButton(
                            onClick = { if (!isChecking) onCheckNow() },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            if (isChecking) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = "Kontrol Et",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    Surface(
                        onClick = onAddClick,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Kanal Ekle",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Ekle",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (channels.isEmpty()) {
                Text(
                    text = "Sevdiğiniz YouTube kanallarını (@kullanici veya URL) ekleyin; yeni videoları tek tıkla kontrol edin veya otomatik indirin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column {
                    channels.forEachIndexed { index, channel ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        PlatformBadge(platform = channel.platform)
                                        Text(
                                            text = channel.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (!channel.lastKnownVideoTitle.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = "Son: ${channel.lastKnownVideoTitle}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { onUnfollow(channel.channelId) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Takipten Çık",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Oto-İndir",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Switch(
                                        checked = channel.autoDownloadLatest,
                                        onCheckedChange = { enabled ->
                                            onToggleAutoDownload(channel.channelId, enabled)
                                        }
                                    )
                                }

                                TextButton(
                                    onClick = { onAnalyzeLatest(channel) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayCircleOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(5.dp))
                                    Text(
                                        text = "Son Videoyu Analiz Et",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        if (index < channels.lastIndex) {
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FollowChannelDialog(
    onConfirm: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var autoDownload by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Subscriptions,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
        },
        title = {
            Text(
                text = "Kanal Takip Et",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "YouTube kanal bağlantısı veya @kullanıcı adını girin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("@kanaladi veya https://youtube.com/...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Yeni Videoları Oto-İndir",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Kontrolde yeni video bulunursa kuyruğa ekler",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = autoDownload,
                        onCheckedChange = { autoDownload = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (input.isNotBlank()) onConfirm(input.trim(), autoDownload) },
                enabled = input.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Takip Et", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RecentMediaCarouselCard(
    task: DownloadTask,
    isPlayingInMiniPlayer: Boolean,
    onPrimaryClick: () -> Unit,
    onLongPress: () -> Unit
) {
    val sizeText = remember(task.fileSizeBytes) {
        FormatUtils.formatBytes(task.fileSizeBytes)
    }
    val metaLine = remember(task.platform, sizeText) {
        listOfNotNull(
            task.platform.displayName,
            sizeText.takeIf { it.isNotBlank() }
        ).joinToString(" · ")
    }
    val badgeText = remember(task.formatLabel, task.targetExtension) {
        task.formatLabel.substringBefore(" • ").trim().ifBlank {
            task.targetExtension.uppercase()
        }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .width(220.dp)
            .bounceClick(pressedScale = 0.96f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onPrimaryClick,
                    onLongClick = onLongPress
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(122.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                TaskThumbnailImage(
                    task = task,
                    modifier = Modifier.fillMaxSize(),
                    iconSize = 32.dp
                )

                // Sol üst kalite/format hapı
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                // Merkez Play / Pause dairesi
                if (task.category == MediaCategory.VIDEO || task.category == MediaCategory.AUDIO) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlayingInMiniPlayer) {
                                Icons.Rounded.Pause
                            } else {
                                Icons.Rounded.PlayArrow
                            },
                            contentDescription = if (isPlayingInMiniPlayer) "Duraklat" else "Oynat",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = metaLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HowToUseTipCard() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Nasıl Kullanılır?",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Herhangi bir uygulamada Paylaş → UlgenTube ile İndir seçin, anında popup açılsın.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun readClipboardRaw(context: Context): String? {
    return runCatching {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
    }.getOrNull()
}

private fun readClipboardUrl(context: Context): String? {
    return UrlSanitizer.extractFirstValidUrl(readClipboardRaw(context))
}
