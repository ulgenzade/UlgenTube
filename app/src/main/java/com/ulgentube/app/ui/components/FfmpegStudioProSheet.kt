package com.ulgentube.app.ui.components

import android.media.MediaMetadataRetriever
import android.net.Uri
import android.view.TextureView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.GifBox
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Merge
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import com.ulgentube.app.domain.model.DownloadStatus
import com.ulgentube.app.domain.model.DownloadTask
import com.ulgentube.app.domain.model.FfmpegStudioAction
import com.ulgentube.app.domain.model.FfmpegStudioOptions
import com.ulgentube.app.domain.model.MediaCategory
import com.ulgentube.app.domain.model.StudioAspectRatio
import com.ulgentube.app.ui.screens.openDownloadedFile
import com.ulgentube.app.ui.screens.shareDownloadedFile
import com.ulgentube.app.util.FormatUtils
import com.ulgentube.app.util.MediaUriHelper
import java.io.File
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class StudioFormatSpec(
    val ext: String,
    val hint: String
)

private val STUDIO_VIDEO_SPECS = listOf(
    StudioFormatSpec("mp4", "Evrensel"),
    StudioFormatSpec("mkv", "Kayıpsız"),
    StudioFormatSpec("webm", "Web"),
    StudioFormatSpec("mov", "Apple"),
    StudioFormatSpec("avi", "Klasik"),
    StudioFormatSpec("ts", "Yayın")
)

private val STUDIO_IMAGE_SPECS = listOf(
    StudioFormatSpec("jpg", "Küçük"),
    StudioFormatSpec("png", "Şeffaf"),
    StudioFormatSpec("webp", "Modern"),
    StudioFormatSpec("bmp", "Ham"),
    StudioFormatSpec("gif", "Klasik")
)

private val STUDIO_AUDIO_SPECS = listOf(
    StudioFormatSpec("mp3", "Standart"),
    StudioFormatSpec("m4a", "Verimli"),
    StudioFormatSpec("aac", "Akış"),
    StudioFormatSpec("flac", "Kayıpsız"),
    StudioFormatSpec("wav", "Stüdyo"),
    StudioFormatSpec("opus", "Hafif"),
    StudioFormatSpec("ogg", "Açık")
)

private val STUDIO_IMAGE_QUALITIES = listOf(75, 85, 92, 100)
private val STUDIO_SPEED_OPTIONS = listOf(0.5f, 0.75f, 1.25f, 1.5f, 2.0f, 3.0f, 4.0f)
private val STUDIO_GIF_FPS_OPTIONS = listOf(8, 12, 15, 24)
private val STUDIO_GIF_WIDTH_OPTIONS = listOf(320, 480, 640)

/**
 * Tam ekran, canlı medya sahneli ve araç rıhtımlı Medya Stüdyosu çalışma alanı.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FfmpegStudioProSheet(
    task: DownloadTask,
    allVideoTasks: List<DownloadTask>,
    onRunStudio: (DownloadTask, FfmpegStudioAction, FfmpegStudioOptions) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    val availableActions = remember(task.category) {
        when (task.category) {
            MediaCategory.IMAGE -> listOf(FfmpegStudioAction.CONVERT_IMAGE)
            MediaCategory.AUDIO -> listOf(
                FfmpegStudioAction.CONVERT_AUDIO,
                FfmpegStudioAction.EXTRACT_MP3
            )
            MediaCategory.VIDEO -> listOf(
                FfmpegStudioAction.CONVERT_VIDEO,
                FfmpegStudioAction.TRIM_VIDEO,
                FfmpegStudioAction.CROP_ASPECT,
                FfmpegStudioAction.CHANGE_SPEED,
                FfmpegStudioAction.COMPRESS_WHATSAPP,
                FfmpegStudioAction.MAKE_GIF,
                FfmpegStudioAction.EXTRACT_MP3,
                FfmpegStudioAction.CONVERT_AUDIO,
                FfmpegStudioAction.REMOVE_AUDIO,
                FfmpegStudioAction.MERGE_VIDEOS
            )
        }
    }

    var selectedAction by remember(task.id, task.category) {
        mutableStateOf(
            when (task.category) {
                MediaCategory.IMAGE -> FfmpegStudioAction.CONVERT_IMAGE
                MediaCategory.AUDIO -> FfmpegStudioAction.CONVERT_AUDIO
                MediaCategory.VIDEO -> FfmpegStudioAction.CONVERT_VIDEO
            }
        )
    }

    val currentExt = remember(task.id, task.targetExtension, task.fileName) {
        task.targetExtension.ifBlank { task.fileName.substringAfterLast('.', "") }.lowercase()
    }

    // CONVERT_VIDEO seçenekleri
    var videoFormat by remember(task.id) {
        mutableStateOf(if (currentExt == "mkv") "mp4" else "mkv")
    }

    // CONVERT_IMAGE seçenekleri
    var imageFormat by remember(task.id) {
        mutableStateOf(if (currentExt == "png") "jpg" else "png")
    }
    var imageQuality by remember(task.id) { mutableIntStateOf(92) }

    // Medya süresi (TRIM_VIDEO & CHANGE_SPEED için)
    var durationSeconds by remember(task.id) { mutableFloatStateOf(120f) }
    var durationDetected by remember(task.id) { mutableStateOf(false) }
    var trimRange by remember(task.id) { mutableStateOf(0f..60f) }

    LaunchedEffect(task.id) {
        if (task.category == MediaCategory.IMAGE) return@LaunchedEffect
        val detectedSec = withContext(Dispatchers.IO) {
            runCatching {
                val uri = MediaUriHelper.resolveTaskUri(context, task) ?: return@runCatching null
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(context, uri)
                    val ms = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                        ?.toLongOrNull() ?: return@runCatching null
                    (ms / 1000f).coerceAtLeast(5f)
                } finally {
                    retriever.release()
                }
            }.getOrNull()
        }
        val maxSec = detectedSec ?: 120f
        durationDetected = detectedSec != null
        durationSeconds = maxSec
        trimRange = 0f..maxSec
    }

    // CONVERT_AUDIO seçenekleri
    var audioFormat by remember(task.id) { mutableStateOf("mp3") }
    var saveAsRingtone by remember(task.id) { mutableStateOf(false) }

    // CHANGE_SPEED seçenekleri
    var speedFactor by remember(task.id) { mutableFloatStateOf(1.5f) }

    // CROP_ASPECT seçenekleri
    var aspectRatio by remember(task.id) { mutableStateOf(StudioAspectRatio.RATIO_9_16) }

    // MAKE_GIF seçenekleri
    var gifFps by remember(task.id) { mutableIntStateOf(12) }
    var gifMaxWidth by remember(task.id) { mutableIntStateOf(480) }
    var useWebp by remember(task.id) { mutableStateOf(false) }

    // MERGE_VIDEOS seçenekleri
    val mergeCandidates = remember(allVideoTasks, task.id) {
        allVideoTasks.filter {
            it.id != task.id &&
                it.status == DownloadStatus.COMPLETED &&
                it.category == MediaCategory.VIDEO &&
                (!it.savedUri.isNullOrBlank() || !it.savedPath.isNullOrBlank())
        }
    }
    val selectedMergeIds = remember(task.id) { mutableStateListOf<String>() }

    val canExecute = when (selectedAction) {
        FfmpegStudioAction.MERGE_VIDEOS -> selectedMergeIds.isNotEmpty()
        FfmpegStudioAction.TRIM_VIDEO -> trimRange.endInclusive > trimRange.start + 0.5f
        else -> true
    }

    val liveSummaryText = remember(
        selectedAction,
        currentExt,
        videoFormat,
        imageFormat,
        imageQuality,
        audioFormat,
        saveAsRingtone,
        trimRange,
        aspectRatio,
        speedFactor,
        useWebp,
        gifFps,
        selectedMergeIds.size
    ) {
        buildLiveOutputSummary(
            action = selectedAction,
            sourceExt = currentExt,
            videoFormat = videoFormat,
            imageFormat = imageFormat,
            imageQuality = imageQuality,
            audioFormat = audioFormat,
            saveAsRingtone = saveAsRingtone,
            trimStart = trimRange.start,
            trimEnd = trimRange.endInclusive,
            aspectRatio = aspectRatio,
            speedFactor = speedFactor,
            useWebp = useWebp,
            gifFps = gifFps,
            mergeExtraCount = selectedMergeIds.size
        )
    }

    val ctaLabel = remember(
        selectedAction,
        videoFormat,
        imageFormat,
        audioFormat,
        saveAsRingtone,
        trimRange,
        aspectRatio,
        speedFactor,
        useWebp,
        selectedMergeIds.size
    ) {
        buildStudioCtaLabel(
            action = selectedAction,
            videoFormat = videoFormat,
            imageFormat = imageFormat,
            audioFormat = audioFormat,
            saveAsRingtone = saveAsRingtone,
            trimStart = trimRange.start,
            trimEnd = trimRange.endInclusive,
            aspectRatio = aspectRatio,
            speedFactor = speedFactor,
            useWebp = useWebp,
            mergeExtraCount = selectedMergeIds.size
        )
    }

    val resolvedMediaUri = remember(task.id, task.savedUri, task.savedPath) {
        MediaUriHelper.resolveTaskUri(context, task)
    }
    var isInlinePlaying by remember(task.id) { mutableStateOf(false) }
    var showFullScreenViewer by remember(task.id) { mutableStateOf(false) }

    Dialog(
        onDismissRequest = {
            isInlinePlaying = false
            onDismiss()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val dialogView = LocalView.current
        SideEffect {
            (dialogView.parent as? DialogWindowProvider)?.window?.let { win ->
                WindowCompat.setDecorFitsSystemWindows(win, false)
            }
        }
        val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding().coerceAtLeast(24.dp)
        val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().coerceAtLeast(36.dp)

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = topInset)
                ) {
                    // 1. Üst Stüdyo Başlık Çubuğu + Canlı Çıktı Özeti Hapı
                    StudioTopHeader(
                        taskTitle = task.title,
                        liveSummaryText = liveSummaryText,
                        onDismiss = {
                            isInlinePlaying = false
                            onDismiss()
                        }
                    )

                    // 2. Canlı Görsel / Oynatılabilir Medya Sahnesi
                    StudioMediaStage(
                        task = task,
                        resolvedMediaUri = resolvedMediaUri,
                        selectedAction = selectedAction,
                        sourceExt = currentExt,
                        durationSeconds = durationSeconds,
                        durationDetected = durationDetected,
                        trimRange = trimRange,
                        aspectRatio = aspectRatio,
                        speedFactor = speedFactor,
                        liveSummaryText = liveSummaryText,
                        mergeExtraCount = selectedMergeIds.size,
                        isInlinePlaying = isInlinePlaying,
                        onToggleInlinePlay = {
                            if (resolvedMediaUri != null && task.category != MediaCategory.IMAGE) {
                                isInlinePlaying = !isInlinePlaying
                            }
                        },
                        onStopInlinePlay = { isInlinePlaying = false },
                        onOpenFullScreen = {
                            isInlinePlaying = false
                            showFullScreenViewer = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    )

                // 3. Kategorize Yatay Araç Rıhtımı
                if (availableActions.size > 1) {
                    Spacer(modifier = Modifier.height(14.dp))
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(
                            items = availableActions,
                            key = { _, action -> action.name }
                        ) { index, action ->
                            StudioToolDockItem(
                                action = action,
                                selected = action == selectedAction,
                                index = index,
                                onClick = { selectedAction = action }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 4. Seçili Araca Özel Çalışma Alanı
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AnimatedContent(
                        targetState = selectedAction,
                        transitionSpec = {
                            (fadeIn(tween(200)) + slideInVertically(tween(220)) { it / 16 })
                                .togetherWith(fadeOut(tween(140)))
                        },
                        label = "studio_workspace_content"
                    ) { action ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                ),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Aksiyon Başlık & Açıklama Şeridi
                            StudioWorkspaceTitleBar(action = action)

                            when (action) {
                                FfmpegStudioAction.CONVERT_VIDEO -> {
                                    StudioFormatGrid(
                                        specs = STUDIO_VIDEO_SPECS,
                                        selectedExt = videoFormat,
                                        currentSourceExt = currentExt,
                                        onSelect = { videoFormat = it }
                                    )
                                }

                                FfmpegStudioAction.CONVERT_IMAGE -> {
                                    StudioFormatGrid(
                                        specs = STUDIO_IMAGE_SPECS,
                                        selectedExt = imageFormat,
                                        currentSourceExt = currentExt,
                                        onSelect = { imageFormat = it }
                                    )

                                    androidx.compose.animation.AnimatedVisibility(
                                        visible = imageFormat in setOf("jpg", "webp")
                                    ) {
                                        StudioQualityCard(
                                            selectedQuality = imageQuality,
                                            onSelectQuality = { imageQuality = it }
                                        )
                                    }
                                }

                                FfmpegStudioAction.CONVERT_AUDIO -> {
                                    StudioFormatGrid(
                                        specs = STUDIO_AUDIO_SPECS,
                                        selectedExt = audioFormat,
                                        currentSourceExt = currentExt,
                                        onSelect = { audioFormat = it }
                                    )
                                    StudioSwitchCard(
                                        title = "Zil Sesi Olarak Kaydet",
                                        subtitle = "Telefonun Ringtones klasörüne kopyalar",
                                        checked = saveAsRingtone,
                                        onCheckedChange = { saveAsRingtone = it }
                                    )
                                }

                                FfmpegStudioAction.TRIM_VIDEO -> {
                                    StudioTrimWorkspace(
                                        durationSeconds = durationSeconds,
                                        trimRange = trimRange,
                                        onRangeChange = { trimRange = it }
                                    )
                                }

                                FfmpegStudioAction.CROP_ASPECT -> {
                                    StudioAspectRatioWorkspace(
                                        selectedRatio = aspectRatio,
                                        onSelectRatio = { aspectRatio = it }
                                    )
                                }

                                FfmpegStudioAction.CHANGE_SPEED -> {
                                    StudioSpeedWorkspace(
                                        durationSeconds = durationSeconds,
                                        speedFactor = speedFactor,
                                        onSelectSpeed = { speedFactor = it }
                                    )
                                }

                                FfmpegStudioAction.MAKE_GIF -> {
                                    StudioGifWorkspace(
                                        gifFps = gifFps,
                                        gifMaxWidth = gifMaxWidth,
                                        useWebp = useWebp,
                                        onSelectFps = { gifFps = it },
                                        onSelectWidth = { gifMaxWidth = it },
                                        onToggleWebp = { useWebp = it }
                                    )
                                }

                                FfmpegStudioAction.COMPRESS_WHATSAPP -> {
                                    StudioPresetSummaryCard(
                                        badge = "Optimize Profil",
                                        rows = listOf(
                                            "Hedef Boyut" to "≤ 16 MB (WhatsApp / Discord)",
                                            "Çözünürlük" to "720p akıllı ölçekleme",
                                            "Video / Ses" to "H.264 + AAC"
                                        )
                                    )
                                }

                                FfmpegStudioAction.EXTRACT_MP3 -> {
                                    StudioPresetSummaryCard(
                                        badge = "Ses Çıkarma",
                                        rows = listOf(
                                            "Çıktı Formatı" to "MP3",
                                            "Ses Kalitesi" to "320 kbps yüksek kalite",
                                            "Kayıt Yeri" to "Müzik / UlgenTube"
                                        )
                                    )
                                }

                                FfmpegStudioAction.REMOVE_AUDIO -> {
                                    StudioPresetSummaryCard(
                                        badge = "Kayıpsız Kopya",
                                        rows = listOf(
                                            "Video Akışı" to "Orijinal kalite korunur",
                                            "Ses Kanalı" to "Tamamen kaldırılır",
                                            "İşlem Hızı" to "Çok hızlı (yeniden kodlanmaz)"
                                        )
                                    )
                                }

                                FfmpegStudioAction.MERGE_VIDEOS -> {
                                    StudioMergeWorkspace(
                                        mainTask = task,
                                        candidates = mergeCandidates,
                                        selectedMergeIds = selectedMergeIds,
                                        onToggleCandidate = { id ->
                                            if (id in selectedMergeIds) {
                                                selectedMergeIds.remove(id)
                                            } else {
                                                selectedMergeIds.add(id)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Sabit Alt Eylem Çubuğu
                StudioBottomActionBar(
                    ctaLabel = ctaLabel,
                    enabled = canExecute,
                    bottomInsetPadding = bottomInset,
                    onClick = {
                        isInlinePlaying = false
                        val orderedMergeUris = selectedMergeIds
                            .mapNotNull { id -> mergeCandidates.find { it.id == id } }
                            .mapNotNull { candidate ->
                                candidate.savedUri?.takeIf { u -> u.isNotBlank() }
                                    ?: candidate.savedPath?.takeIf { p -> p.isNotBlank() }?.let { p ->
                                        Uri.fromFile(File(p)).toString()
                                    }
                            }
                        val options = FfmpegStudioOptions(
                            trimStartSeconds = trimRange.start,
                            trimEndSeconds = trimRange.endInclusive,
                            audioFormat = audioFormat,
                            saveAsRingtone = saveAsRingtone,
                            speedFactor = speedFactor,
                            aspectRatio = aspectRatio,
                            gifFps = gifFps,
                            gifMaxWidth = gifMaxWidth,
                            useWebp = useWebp,
                            mergeSourceUris = orderedMergeUris,
                            videoFormat = videoFormat,
                            imageFormat = imageFormat,
                            imageQuality = imageQuality
                        )
                        onRunStudio(task, selectedAction, options)
                    }
                )
            }

                if (showFullScreenViewer) {
                    InAppMediaViewerOverlay(
                        task = task,
                        onDismiss = { showFullScreenViewer = false },
                        onShare = { shareDownloadedFile(context, it) },
                        onOpenExternal = { openDownloadedFile(context, it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioTopHeader(
    taskTitle: String,
    liveSummaryText: String,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onDismiss,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .size(40.dp)
                .bounceClick(pressedScale = 0.90f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Stüdyoyu Kapat",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Medya Stüdyosu",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = taskTitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            )
        ) {
            AnimatedContent(
                targetState = liveSummaryText,
                transitionSpec = { fadeIn(tween(180)).togetherWith(fadeOut(tween(120))) },
                label = "studio_live_pill"
            ) { summary ->
                Text(
                    text = summary,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun StudioMediaStage(
    task: DownloadTask,
    resolvedMediaUri: Uri?,
    selectedAction: FfmpegStudioAction,
    sourceExt: String,
    durationSeconds: Float,
    durationDetected: Boolean,
    trimRange: ClosedFloatingPointRange<Float>,
    aspectRatio: StudioAspectRatio,
    speedFactor: Float,
    liveSummaryText: String,
    mergeExtraCount: Int,
    isInlinePlaying: Boolean,
    onToggleInlinePlay: () -> Unit,
    onStopInlinePlay: () -> Unit,
    onOpenFullScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val canPlayInline = resolvedMediaUri != null && task.category != MediaCategory.IMAGE
    val canOpenFullScreen = resolvedMediaUri != null
    var hasActivatedInlinePlayer by remember(task.id) { mutableStateOf(false) }
    var videoAspectRatio by remember(task.id) { mutableFloatStateOf(16f / 9f) }
    var textureViewRef by remember(task.id) { mutableStateOf<TextureView?>(null) }

    LaunchedEffect(isInlinePlaying) {
        if (isInlinePlaying) {
            hasActivatedInlinePlayer = true
        }
    }

    val exoPlayer = remember(task.id, resolvedMediaUri, hasActivatedInlinePlayer) {
        if (canPlayInline && hasActivatedInlinePlayer && resolvedMediaUri != null) {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(resolvedMediaUri))
                prepare()
            }
        } else {
            null
        }
    }

    DisposableEffect(exoPlayer) {
        val player = exoPlayer
        if (player == null) {
            onDispose { }
        } else {
            val listener = object : Player.Listener {
                override fun onVideoSizeChanged(videoSize: VideoSize) {
                    if (videoSize.width > 0 && videoSize.height > 0) {
                        videoAspectRatio = (videoSize.width.toFloat() / videoSize.height.toFloat())
                            .coerceIn(0.4f, 3.0f)
                    }
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        player.pause()
                        player.seekTo(0L)
                        onStopInlinePlay()
                    }
                }
            }
            player.addListener(listener)
            textureViewRef?.let { tv ->
                if (task.category == MediaCategory.VIDEO) {
                    player.setVideoTextureView(tv)
                }
            }
            onDispose {
                player.removeListener(listener)
                textureViewRef?.let { tv -> player.clearVideoTextureView(tv) }
                player.release()
            }
        }
    }

    LaunchedEffect(exoPlayer, isInlinePlaying) {
        exoPlayer?.let { player ->
            if (isInlinePlaying) {
                if (player.playbackState == Player.STATE_ENDED) {
                    player.seekTo(0L)
                }
                player.play()
            } else {
                player.pause()
            }
        }
    }

    LaunchedEffect(exoPlayer, selectedAction, speedFactor) {
        exoPlayer?.let { player ->
            player.setPlaybackSpeed(
                if (selectedAction == FfmpegStudioAction.CHANGE_SPEED) speedFactor else 1f
            )
            player.volume = if (selectedAction == FfmpegStudioAction.REMOVE_AUDIO) 0f else 1f
        }
    }

    LaunchedEffect(exoPlayer, selectedAction, trimRange.start) {
        val player = exoPlayer ?: return@LaunchedEffect
        if (selectedAction == FfmpegStudioAction.TRIM_VIDEO && isInlinePlaying) {
            player.seekTo((trimRange.start * 1000L).toLong().coerceAtLeast(0L))
        }
    }

    val stageShape = RoundedCornerShape(24.dp)
    val animatedTargetRatio by animateFloatAsState(
        targetValue = aspectRatio.ratioW.toFloat() / aspectRatio.ratioH.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "studio_crop_ratio"
    )

    Surface(
        modifier = modifier.height(190.dp),
        shape = stageShape,
        color = Color(0xFF070B12),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(enabled = canPlayInline || canOpenFullScreen) {
                    if (task.category == MediaCategory.IMAGE) {
                        if (canOpenFullScreen) onOpenFullScreen()
                    } else if (canPlayInline) {
                        onToggleInlinePlay()
                    }
                }
        ) {
            // Arka plan medya kapağı
            TaskThumbnailImage(
                task = task,
                modifier = Modifier.fillMaxSize(),
                iconSize = 44.dp
            )

            // Canlı Video Oynatma Katmanı (Yalnızca Video modunda oynatılınca görünür)
            if (exoPlayer != null && task.category == MediaCategory.VIDEO && hasActivatedInlinePlayer) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF070B12)),
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        factory = { ctx ->
                            TextureView(ctx).also { tv ->
                                textureViewRef = tv
                                exoPlayer.setVideoTextureView(tv)
                            }
                        },
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(videoAspectRatio, matchHeightConstraintsFirst = true)
                    )
                }
            }

            // Okunabilirlik için üst/alt koyu degrade
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xAA070B12),
                                if (isInlinePlaying) Color(0x08070B12) else Color(0x28070B12),
                                Color(0xCC070B12)
                            )
                        )
                    )
            )

            // Sol üst kaynak medya bilgisi
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StageBadgePill(
                    text = sourceExt.uppercase().ifBlank {
                        when (task.category) {
                            MediaCategory.VIDEO -> "VİDEO"
                            MediaCategory.AUDIO -> "SES"
                            MediaCategory.IMAGE -> "GÖRSEL"
                        }
                    },
                    highlighted = false
                )
                if (task.category != MediaCategory.IMAGE && durationDetected) {
                    StageBadgePill(
                        text = formatTimeSec(durationSeconds),
                        highlighted = false
                    )
                }
                val sizeLabel = FormatUtils.formatBytes(task.fileSizeBytes)
                if (sizeLabel.isNotBlank()) {
                    StageBadgePill(text = sizeLabel, highlighted = false)
                }
            }

            // Sağ üst eylemler: (CROP modunda Oynat/Duraklat) + Tam Ekran Aç
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (canPlayInline && (selectedAction == FfmpegStudioAction.CROP_ASPECT || isInlinePlaying)) {
                    Surface(
                        onClick = onToggleInlinePlay,
                        shape = CircleShape,
                        color = if (isInlinePlaying) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            Color(0xC8101724)
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.50f)
                        ),
                        modifier = Modifier
                            .size(36.dp)
                            .bounceClick(pressedScale = 0.90f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isInlinePlaying) {
                                    Icons.Rounded.Pause
                                } else {
                                    Icons.Rounded.PlayArrow
                                },
                                contentDescription = if (isInlinePlaying) "Duraklat" else "Oynat",
                                tint = if (isInlinePlaying) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    Color.White
                                },
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (canOpenFullScreen) {
                    Surface(
                        onClick = onOpenFullScreen,
                        shape = CircleShape,
                        color = Color(0xC8101724),
                        border = BorderStroke(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier
                            .size(36.dp)
                            .bounceClick(pressedScale = 0.90f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Fullscreen,
                                contentDescription = "Tam Ekran Aç",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Merkez Oynat/Duraklat düğmesi (CROP dışındaki Video/Ses araçlarında, oynatılırken gizlenir veya hafifler)
            if (canPlayInline && selectedAction != FfmpegStudioAction.CROP_ASPECT && !isInlinePlaying) {
                Surface(
                    onClick = onToggleInlinePlay,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(48.dp)
                        .bounceClick(pressedScale = 0.90f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Sahne Önizlemesini Oynat",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // Aksiyona özel canlı sahne katmanı
            AnimatedContent(
                targetState = selectedAction,
                transitionSpec = { fadeIn(tween(200)).togetherWith(fadeOut(tween(150))) },
                modifier = Modifier.fillMaxSize(),
                label = "studio_stage_overlay"
            ) { action ->
                Box(modifier = Modifier.fillMaxSize()) {
                    when (action) {
                        FfmpegStudioAction.CROP_ASPECT -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 24.dp, vertical = 22.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .aspectRatio(animatedTargetRatio, matchHeightConstraintsFirst = true)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                        )
                                        .border(
                                            width = 2.dp,
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(12.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    StageBadgePill(
                                        text = "${aspectRatio.ratioW}:${aspectRatio.ratioH}",
                                        highlighted = true
                                    )
                                }
                            }
                        }

                        FfmpegStudioAction.TRIM_VIDEO -> {
                            val total = durationSeconds.coerceAtLeast(1f)
                            val startFrac = (trimRange.start / total).coerceIn(0f, 1f)
                            val endFrac = (trimRange.endInclusive / total).coerceIn(startFrac, 1f)
                            val selectedSec = (trimRange.endInclusive - trimRange.start).coerceAtLeast(0f)

                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StageBadgePill(
                                        text = "${formatTimeSec(trimRange.start)} → ${formatTimeSec(trimRange.endInclusive)}",
                                        highlighted = false
                                    )
                                    StageBadgePill(
                                        text = "Seçili: ${selectedSec.toInt().coerceAtLeast(1)} sn",
                                        highlighted = true
                                    )
                                }

                                // Mini zaman çizelgesi önizlemesi
                                BoxWithConstraints(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f))
                                ) {
                                    val barWidth = maxWidth
                                    val activeFraction = (endFrac - startFrac).coerceAtLeast(0.03f)
                                    Box(
                                        modifier = Modifier
                                            .offset(x = barWidth * startFrac)
                                            .width(barWidth * activeFraction)
                                            .fillMaxHeight()
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }
                            }
                        }

                        FfmpegStudioAction.CHANGE_SPEED -> {
                            val newDuration = (durationSeconds / speedFactor.coerceAtLeast(0.25f))
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StageBadgePill(
                                    text = formatSpeedLabel(speedFactor),
                                    highlighted = true
                                )
                                StageBadgePill(
                                    text = "Tahmini Süre: ${formatTimeSec(newDuration)}",
                                    highlighted = false
                                )
                            }
                        }

                        FfmpegStudioAction.REMOVE_AUDIO -> {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(14.dp),
                                shape = CircleShape,
                                color = Color(0xD9101724),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Ses Kanalı Kaldırılacak",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        FfmpegStudioAction.MERGE_VIDEOS -> {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(14.dp)
                            ) {
                                StageBadgePill(
                                    text = if (mergeExtraCount == 0) {
                                        "Ana Klip Hazır · Aşağıdan Video Ekle"
                                    } else {
                                        "Ana Klip + $mergeExtraCount Video (${mergeExtraCount + 1} Klip)"
                                    },
                                    highlighted = mergeExtraCount > 0
                                )
                            }
                        }

                        else -> {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(14.dp),
                                shape = CircleShape,
                                color = Color(0xDD101724),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = studioActionIcon(action),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = liveSummaryText,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StageBadgePill(
    text: String,
    highlighted: Boolean
) {
    Surface(
        shape = CircleShape,
        color = if (highlighted) {
            MaterialTheme.colorScheme.primary
        } else {
            Color(0xC8101724)
        }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (highlighted) MaterialTheme.colorScheme.onPrimary else Color.White,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun StudioToolDockItem(
    action: FfmpegStudioAction,
    selected: Boolean,
    index: Int,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = tween(200),
        label = "dock_item_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(200),
        label = "dock_item_fg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(200),
        label = "dock_item_icon"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.03f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dock_item_scale"
    )

    Surface(
        onClick = onClick,
        modifier = Modifier
            .width(76.dp)
            .height(74.dp)
            .staggeredEntrance(index = index, stepDelayMs = 24L)
            .bounceClick(pressedScale = 0.92f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = if (selected) {
            null
        } else {
            BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = studioActionIcon(action),
                contentDescription = action.displayName,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = studioShortLabel(action),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun StudioWorkspaceTitleBar(action: FfmpegStudioAction) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = studioActionIcon(action),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = action.displayName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = action.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StudioFormatGrid(
    specs: List<StudioFormatSpec>,
    selectedExt: String,
    currentSourceExt: String,
    onSelect: (String) -> Unit
) {
    val rows = remember(specs) { specs.chunked(3) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { rowSpecs ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowSpecs.forEach { spec ->
                    val isSelected = spec.ext == selectedExt
                    val isSameAsSource = spec.ext == currentSourceExt
                    val bg by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        animationSpec = tween(180),
                        label = "fmt_card_bg"
                    )
                    Surface(
                        onClick = { onSelect(spec.ext) },
                        modifier = Modifier
                            .weight(1f)
                            .bounceClick(pressedScale = 0.95f),
                        shape = RoundedCornerShape(18.dp),
                        color = bg,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = spec.ext.uppercase(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Seçili",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (isSameAsSource) "Mevcut" else spec.hint,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                repeat(3 - rowSpecs.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StudioQualityCard(
    selectedQuality: Int,
    onSelectQuality: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Görsel Kalitesi",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "%$selectedQuality",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                STUDIO_IMAGE_QUALITIES.forEach { q ->
                    StudioOptionPill(
                        label = "%$q",
                        selected = q == selectedQuality,
                        onClick = { onSelectQuality(q) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioSwitchCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            UlgenSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

@Composable
private fun StudioTrimWorkspace(
    durationSeconds: Float,
    trimRange: ClosedFloatingPointRange<Float>,
    onRangeChange: (ClosedFloatingPointRange<Float>) -> Unit
) {
    val maxSec = durationSeconds.coerceAtLeast(5f)
    val selectedSpanSec = (trimRange.endInclusive - trimRange.start).coerceAtLeast(0f)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 3'lü Zaman Okuma Kartları
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TrimTimeBox(
                    label = "Başlangıç",
                    value = formatTimeSec(trimRange.start),
                    highlighted = false,
                    modifier = Modifier.weight(1f)
                )
                TrimTimeBox(
                    label = "Seçili Süre",
                    value = "${selectedSpanSec.toInt().coerceAtLeast(1)} sn",
                    highlighted = true,
                    modifier = Modifier.weight(1f)
                )
                TrimTimeBox(
                    label = "Bitiş",
                    value = formatTimeSec(trimRange.endInclusive),
                    highlighted = false,
                    modifier = Modifier.weight(1f)
                )
            }

            RangeSlider(
                value = trimRange,
                onValueChange = { updated ->
                    val start = updated.start.coerceAtLeast(0f)
                    val end = updated.endInclusive.coerceAtLeast(start + 1f).coerceAtMost(maxSec)
                    onRangeChange(start..end)
                },
                valueRange = 0f..maxSec,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            )

            // Hızlı Kırpma Kısayolları
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (maxSec > 16f) {
                    StudioOptionPill(
                        label = "İlk 15 sn",
                        selected = trimRange.start < 0.5f &&
                            kotlin.math.abs(trimRange.endInclusive - 15f) < 1f,
                        onClick = { onRangeChange(0f..15f.coerceAtMost(maxSec)) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (maxSec > 32f) {
                    StudioOptionPill(
                        label = "İlk 30 sn",
                        selected = trimRange.start < 0.5f &&
                            kotlin.math.abs(trimRange.endInclusive - 30f) < 1f,
                        onClick = { onRangeChange(0f..30f.coerceAtMost(maxSec)) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (maxSec > 62f) {
                    StudioOptionPill(
                        label = "İlk 60 sn",
                        selected = trimRange.start < 0.5f &&
                            kotlin.math.abs(trimRange.endInclusive - 60f) < 1f,
                        onClick = { onRangeChange(0f..60f.coerceAtMost(maxSec)) },
                        modifier = Modifier.weight(1f)
                    )
                }
                StudioOptionPill(
                    label = "Tümü",
                    selected = trimRange.start < 0.5f &&
                        kotlin.math.abs(trimRange.endInclusive - maxSec) < 1f,
                    onClick = { onRangeChange(0f..maxSec) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TrimTimeBox(
    label: String,
    value: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlighted) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = if (highlighted) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StudioAspectRatioWorkspace(
    selectedRatio: StudioAspectRatio,
    onSelectRatio: (StudioAspectRatio) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StudioAspectRatio.entries.forEach { ratio ->
            val isSelected = ratio == selectedRatio
            val bg by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
                animationSpec = tween(180),
                label = "aspect_card_bg"
            )
            val platformHint = when (ratio) {
                StudioAspectRatio.RATIO_9_16 -> "Reels / Shorts"
                StudioAspectRatio.RATIO_1_1 -> "Instagram"
                StudioAspectRatio.RATIO_16_9 -> "YouTube"
            }

            Surface(
                onClick = { onSelectRatio(ratio) },
                modifier = Modifier
                    .weight(1f)
                    .bounceClick(pressedScale = 0.94f),
                shape = RoundedCornerShape(20.dp),
                color = bg,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    }
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Orantılı mini çerçeve çizimi
                    Box(
                        modifier = Modifier.height(42.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val previewSizeModifier = when (ratio) {
                            StudioAspectRatio.RATIO_9_16 -> Modifier.size(width = 23.dp, height = 40.dp)
                            StudioAspectRatio.RATIO_1_1 -> Modifier.size(32.dp)
                            StudioAspectRatio.RATIO_16_9 -> Modifier.size(width = 44.dp, height = 25.dp)
                        }
                        Box(
                            modifier = previewSizeModifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHighest
                                    }
                                )
                                .border(
                                    width = 1.8.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                )
                        )
                    }

                    Text(
                        text = "${ratio.ratioW}:${ratio.ratioH}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    Text(
                        text = platformHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudioSpeedWorkspace(
    durationSeconds: Float,
    speedFactor: Float,
    onSelectSpeed: (Float) -> Unit
) {
    val estimatedDuration = (durationSeconds / speedFactor.coerceAtLeast(0.25f))
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Büyük canlı hız + süre göstergesi kartı
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Oynatma Hızı",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatSpeedLabel(speedFactor),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Tahmini Süre",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${formatTimeSec(durationSeconds)} → ${formatTimeSec(estimatedDuration)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Hız kapsülleri
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            STUDIO_SPEED_OPTIONS.forEach { spd ->
                StudioOptionPill(
                    label = formatSpeedLabel(spd),
                    selected = kotlin.math.abs(speedFactor - spd) < 0.05f,
                    onClick = { onSelectSpeed(spd) },
                    modifier = Modifier.width(76.dp)
                )
            }
        }
    }
}

@Composable
private fun StudioGifWorkspace(
    gifFps: Int,
    gifMaxWidth: Int,
    useWebp: Boolean,
    onSelectFps: (Int) -> Unit,
    onSelectWidth: (Int) -> Unit,
    onToggleWebp: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Kare Hızı (FPS)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    STUDIO_GIF_FPS_OPTIONS.forEach { fps ->
                        StudioOptionPill(
                            label = "$fps FPS",
                            selected = gifFps == fps,
                            onClick = { onSelectFps(fps) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                )

                Text(
                    text = "Çözünürlük Genişliği",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    STUDIO_GIF_WIDTH_OPTIONS.forEach { width ->
                        StudioOptionPill(
                            label = "${width}p",
                            selected = gifMaxWidth == width,
                            onClick = { onSelectWidth(width) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        StudioSwitchCard(
            title = "Hareketli WebP Olarak Kaydet",
            subtitle = "GIF'e kıyasla çok daha küçük dosya boyutu sağlar",
            checked = useWebp,
            onCheckedChange = onToggleWebp
        )
    }
}

@Composable
private fun StudioPresetSummaryCard(
    badge: String,
    rows: List<Pair<String, String>>
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            rows.forEachIndexed { idx, (key, value) ->
                if (idx > 0) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = key,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioMergeWorkspace(
    mainTask: DownloadTask,
    candidates: List<DownloadTask>,
    selectedMergeIds: List<String>,
    onToggleCandidate: (String) -> Unit
) {
    if (candidates.isEmpty()) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Merge,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "Birleştirilecek başka video bulunamadı",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "İndirmeler listende tamamlanmış en az bir başka video olmalı.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ana Video: ${mainTask.title}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${selectedMergeIds.size} eklendi",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            candidates.forEach { candidate ->
                val orderIndex = selectedMergeIds.indexOf(candidate.id)
                val isSelected = orderIndex >= 0
                val bg by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    animationSpec = tween(180),
                    label = "merge_card_bg"
                )
                Surface(
                    onClick = { onToggleCandidate(candidate.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .bounceClick(pressedScale = 0.97f),
                    shape = RoundedCornerShape(18.dp),
                    color = bg,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 64.dp, height = 46.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            TaskThumbnailImage(
                                task = candidate,
                                modifier = Modifier.fillMaxSize(),
                                iconSize = 22.dp
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = candidate.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = candidate.targetExtension.uppercase().ifBlank { "VİDEO" },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (isSelected) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${orderIndex + 2}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .border(
                                        width = 1.5.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioBottomActionBar(
    ctaLabel: String,
    enabled: Boolean,
    bottomInsetPadding: Dp = 36.dp,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
            )
            Button(
                onClick = onClick,
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = bottomInsetPadding + 14.dp)
                    .height(54.dp)
                    .bounceClick(pressedScale = 0.97f),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoFixHigh,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                AnimatedContent(
                    targetState = ctaLabel,
                    transitionSpec = { fadeIn(tween(180)).togetherWith(fadeOut(tween(120))) },
                    label = "studio_cta_label"
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioOptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = tween(180),
        label = "studio_pill_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(180),
        label = "studio_pill_fg"
    )
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        modifier = modifier
            .height(38.dp)
            .bounceClick(pressedScale = 0.94f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

private fun formatTimeSec(seconds: Float): String {
    val total = seconds.toInt().coerceAtLeast(0)
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) {
        String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    } else {
        String.format(Locale.US, "%02d:%02d", m, s)
    }
}

private fun formatSpeedLabel(speed: Float): String {
    return if (speed % 1f == 0f) {
        "${speed.toInt()}.0x"
    } else {
        "${speed}x"
    }
}

private fun buildLiveOutputSummary(
    action: FfmpegStudioAction,
    sourceExt: String,
    videoFormat: String,
    imageFormat: String,
    imageQuality: Int,
    audioFormat: String,
    saveAsRingtone: Boolean,
    trimStart: Float,
    trimEnd: Float,
    aspectRatio: StudioAspectRatio,
    speedFactor: Float,
    useWebp: Boolean,
    gifFps: Int,
    mergeExtraCount: Int
): String {
    val srcUpper = sourceExt.uppercase()
    return when (action) {
        FfmpegStudioAction.CONVERT_VIDEO -> {
            if (srcUpper.isNotBlank()) "$srcUpper → ${videoFormat.uppercase()}" else "→ ${videoFormat.uppercase()}"
        }
        FfmpegStudioAction.CONVERT_IMAGE -> {
            if (imageFormat in setOf("jpg", "webp")) {
                "${imageFormat.uppercase()} %$imageQuality"
            } else {
                imageFormat.uppercase()
            }
        }
        FfmpegStudioAction.CONVERT_AUDIO -> {
            if (saveAsRingtone) "${audioFormat.uppercase()} · Zil" else audioFormat.uppercase()
        }
        FfmpegStudioAction.EXTRACT_MP3 -> "MP3 320k"
        FfmpegStudioAction.TRIM_VIDEO -> "${(trimEnd - trimStart).toInt().coerceAtLeast(1)} sn"
        FfmpegStudioAction.CROP_ASPECT -> "${aspectRatio.ratioW}:${aspectRatio.ratioH}"
        FfmpegStudioAction.CHANGE_SPEED -> formatSpeedLabel(speedFactor)
        FfmpegStudioAction.COMPRESS_WHATSAPP -> "≤ 16 MB"
        FfmpegStudioAction.MAKE_GIF -> "${if (useWebp) "WebP" else "GIF"} ${gifFps}fps"
        FfmpegStudioAction.REMOVE_AUDIO -> "Sessiz"
        FfmpegStudioAction.MERGE_VIDEOS -> "${mergeExtraCount + 1} Klip"
    }
}

private fun buildStudioCtaLabel(
    action: FfmpegStudioAction,
    videoFormat: String,
    imageFormat: String,
    audioFormat: String,
    saveAsRingtone: Boolean,
    trimStart: Float,
    trimEnd: Float,
    aspectRatio: StudioAspectRatio,
    speedFactor: Float,
    useWebp: Boolean,
    mergeExtraCount: Int
): String = when (action) {
    FfmpegStudioAction.CONVERT_VIDEO -> "${videoFormat.uppercase()} Olarak Dönüştür"
    FfmpegStudioAction.CONVERT_IMAGE -> "${imageFormat.uppercase()} Olarak Dönüştür"
    FfmpegStudioAction.CONVERT_AUDIO -> if (saveAsRingtone) {
        "${audioFormat.uppercase()} Zil Sesi Oluştur"
    } else {
        "${audioFormat.uppercase()} Olarak Dönüştür"
    }
    FfmpegStudioAction.EXTRACT_MP3 -> "MP3 Sesini Çıkar"
    FfmpegStudioAction.TRIM_VIDEO -> "Videoyu Kırp (${(trimEnd - trimStart).toInt().coerceAtLeast(1)} sn)"
    FfmpegStudioAction.CROP_ASPECT -> "${aspectRatio.ratioW}:${aspectRatio.ratioH} Olarak Kırp"
    FfmpegStudioAction.CHANGE_SPEED -> "${formatSpeedLabel(speedFactor)} Hızında Oluştur"
    FfmpegStudioAction.COMPRESS_WHATSAPP -> "WhatsApp İçin Sıkıştır"
    FfmpegStudioAction.MAKE_GIF -> "${if (useWebp) "WebP" else "GIF"} Oluştur"
    FfmpegStudioAction.REMOVE_AUDIO -> "Sesi Kaldır"
    FfmpegStudioAction.MERGE_VIDEOS -> if (mergeExtraCount == 0) {
        "Birleştirilecek Video Seç"
    } else {
        "${mergeExtraCount + 1} Videoyu Birleştir"
    }
}

private fun studioShortLabel(action: FfmpegStudioAction): String = when (action) {
    FfmpegStudioAction.CONVERT_VIDEO -> "Dönüştür"
    FfmpegStudioAction.CONVERT_IMAGE -> "Dönüştür"
    FfmpegStudioAction.EXTRACT_MP3 -> "MP3 Çıkar"
    FfmpegStudioAction.COMPRESS_WHATSAPP -> "Sıkıştır"
    FfmpegStudioAction.MAKE_GIF -> "GIF"
    FfmpegStudioAction.REMOVE_AUDIO -> "Sessiz"
    FfmpegStudioAction.TRIM_VIDEO -> "Kırp"
    FfmpegStudioAction.MERGE_VIDEOS -> "Birleştir"
    FfmpegStudioAction.CONVERT_AUDIO -> "Ses"
    FfmpegStudioAction.CHANGE_SPEED -> "Hız"
    FfmpegStudioAction.CROP_ASPECT -> "Oran"
}

private fun studioActionIcon(action: FfmpegStudioAction): ImageVector = when (action) {
    FfmpegStudioAction.CONVERT_VIDEO -> Icons.Rounded.Movie
    FfmpegStudioAction.CONVERT_IMAGE -> Icons.Rounded.Image
    FfmpegStudioAction.EXTRACT_MP3 -> Icons.Rounded.MusicNote
    FfmpegStudioAction.COMPRESS_WHATSAPP -> Icons.Rounded.Compress
    FfmpegStudioAction.MAKE_GIF -> Icons.Rounded.GifBox
    FfmpegStudioAction.REMOVE_AUDIO -> Icons.AutoMirrored.Rounded.VolumeOff
    FfmpegStudioAction.TRIM_VIDEO -> Icons.Rounded.ContentCut
    FfmpegStudioAction.MERGE_VIDEOS -> Icons.Rounded.Merge
    FfmpegStudioAction.CONVERT_AUDIO -> Icons.Rounded.AudioFile
    FfmpegStudioAction.CHANGE_SPEED -> Icons.Rounded.Speed
    FfmpegStudioAction.CROP_ASPECT -> Icons.Rounded.AspectRatio
}
