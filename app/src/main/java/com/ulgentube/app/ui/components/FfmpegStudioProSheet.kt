package com.ulgentube.app.ui.components

import android.media.MediaMetadataRetriever
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material.icons.rounded.GifBox
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Merge
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ulgentube.app.domain.model.DownloadStatus
import com.ulgentube.app.domain.model.DownloadTask
import com.ulgentube.app.domain.model.FfmpegStudioAction
import com.ulgentube.app.domain.model.FfmpegStudioOptions
import com.ulgentube.app.domain.model.MediaCategory
import com.ulgentube.app.domain.model.StudioAspectRatio
import com.ulgentube.app.util.FormatUtils
import com.ulgentube.app.util.MediaUriHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val STUDIO_VIDEO_FORMATS = listOf("mp4", "mkv", "webm", "mov", "avi", "ts")
private val STUDIO_IMAGE_FORMATS = listOf("jpg", "png", "webp", "bmp", "gif")
private val STUDIO_IMAGE_QUALITIES = listOf(75, 85, 92, 100)
private val STUDIO_AUDIO_FORMATS = listOf("mp3", "m4a", "aac", "flac", "wav", "opus", "ogg")
private val STUDIO_SPEED_OPTIONS = listOf(0.5f, 0.75f, 1.25f, 1.5f, 2.0f, 3.0f, 4.0f)
private val STUDIO_GIF_FPS_OPTIONS = listOf(8, 12, 15, 24)
private val STUDIO_GIF_WIDTH_OPTIONS = listOf(320, 480, 640)

/**
 * Geniş format dönüştürme (Video/Görsel/Ses) ve FFmpeg Stüdyo Pro alt sayfası.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FfmpegStudioProSheet(
    task: DownloadTask,
    allVideoTasks: List<DownloadTask>,
    onRunStudio: (DownloadTask, FfmpegStudioAction, FfmpegStudioOptions) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val availableActions = remember(task.category) {
        when (task.category) {
            MediaCategory.IMAGE -> listOf(FfmpegStudioAction.CONVERT_IMAGE)
            MediaCategory.AUDIO -> listOf(
                FfmpegStudioAction.CONVERT_AUDIO,
                FfmpegStudioAction.EXTRACT_MP3
            )
            MediaCategory.VIDEO -> FfmpegStudioAction.entries.filter {
                it != FfmpegStudioAction.CONVERT_IMAGE
            }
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

    // Video süresi (TRIM_VIDEO RangeSlider için)
    var durationSeconds by remember { mutableFloatStateOf(120f) }
    var trimRange by remember { mutableStateOf(0f..60f) }

    LaunchedEffect(task.id) {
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
        durationSeconds = maxSec
        trimRange = 0f..maxSec
    }

    // CONVERT_AUDIO seçenekleri
    var audioFormat by remember { mutableStateOf("mp3") }
    var saveAsRingtone by remember { mutableStateOf(false) }

    // CHANGE_SPEED seçenekleri
    var speedFactor by remember { mutableFloatStateOf(1.5f) }

    // CROP_ASPECT seçenekleri
    var aspectRatio by remember { mutableStateOf(StudioAspectRatio.RATIO_9_16) }

    // MAKE_GIF seçenekleri
    var gifFps by remember { mutableIntStateOf(12) }
    var gifMaxWidth by remember { mutableIntStateOf(480) }
    var useWebp by remember { mutableStateOf(false) }

    // MERGE_VIDEOS seçenekleri
    val mergeCandidates = remember(allVideoTasks, task.id) {
        allVideoTasks.filter {
            it.id != task.id &&
                it.status == DownloadStatus.COMPLETED &&
                it.category == MediaCategory.VIDEO &&
                (!it.savedUri.isNullOrBlank() || !it.savedPath.isNullOrBlank())
        }
    }
    val selectedMergeIds = remember { mutableStateListOf<String>() }

    val canExecute = when (selectedAction) {
        FfmpegStudioAction.MERGE_VIDEOS -> selectedMergeIds.isNotEmpty()
        FfmpegStudioAction.TRIM_VIDEO -> trimRange.endInclusive > trimRange.start + 0.5f
        else -> true
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Başlık
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FFmpeg Stüdyo Pro",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Kapat",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 9 Aksiyon Seçici Izgarası (FlowRow)
            Text(
                text = "İşlem Seçin",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableActions.forEach { action ->
                    val isSelected = selectedAction == action
                    val chipContainerColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                        animationSpec = tween(200),
                        label = "studio_action_bg"
                    )
                    val chipContentColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        animationSpec = tween(200),
                        label = "studio_action_fg"
                    )
                    val chipIconTint by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                        animationSpec = tween(200),
                        label = "studio_action_icon"
                    )
                    Surface(
                        onClick = { selectedAction = action },
                        shape = RoundedCornerShape(10.dp),
                        color = chipContainerColor
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = studioActionIcon(action),
                                contentDescription = null,
                                tint = chipIconTint,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = action.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = chipContentColor
                            )
                        }
                    }
                }
            }

            // Seçili Aksiyon Açıklaması ve Bağlamsal Ayar Kartı
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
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
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = studioActionIcon(selectedAction),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedAction.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = selectedAction.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Bağlamsal Parametreler
                    AnimatedContent(
                        targetState = selectedAction,
                        transitionSpec = {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(140))
                        },
                        label = "studio_action_params"
                    ) { action ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            when (action) {
                        FfmpegStudioAction.CONVERT_VIDEO -> {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            Text(
                                text = "Hedef Video Formatı",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                STUDIO_VIDEO_FORMATS.forEach { fmt ->
                                    StudioOptionChip(
                                        label = fmt.uppercase(),
                                        selected = videoFormat == fmt,
                                        onClick = { videoFormat = fmt }
                                    )
                                }
                            }
                            Text(
                                text = "Uyumlu kodeklerde kalite kayıpsız hızlı aktarım (remux), gerekirse otomatik yeniden kodlama yapılır.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        FfmpegStudioAction.CONVERT_IMAGE -> {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            Text(
                                text = "Hedef Görsel Formatı",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                STUDIO_IMAGE_FORMATS.forEach { fmt ->
                                    StudioOptionChip(
                                        label = fmt.uppercase(),
                                        selected = imageFormat == fmt,
                                        onClick = { imageFormat = fmt }
                                    )
                                }
                            }
                            if (imageFormat == "jpg" || imageFormat == "webp") {
                                Text(
                                    text = "Sıkıştırma Kalitesi (%$imageQuality)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    STUDIO_IMAGE_QUALITIES.forEach { q ->
                                        StudioOptionChip(
                                            label = "%$q",
                                            selected = imageQuality == q,
                                            onClick = { imageQuality = q },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        FfmpegStudioAction.TRIM_VIDEO -> {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Başlangıç: ${FormatUtils.formatDuration(trimRange.start.toLong()).ifBlank { "00:00" }}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Bitiş: ${FormatUtils.formatDuration(trimRange.endInclusive.toLong()).ifBlank { "00:00" }}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            RangeSlider(
                                value = trimRange,
                                onValueChange = { trimRange = it },
                                valueRange = 0f..durationSeconds.coerceAtLeast(5f),
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                            )
                        }

                        FfmpegStudioAction.CONVERT_AUDIO -> {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            Text(
                                text = "Hedef Ses Formatı",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                STUDIO_AUDIO_FORMATS.forEach { fmt ->
                                    val selected = audioFormat == fmt
                                    StudioOptionChip(
                                        label = fmt.uppercase(),
                                        selected = selected,
                                        onClick = { audioFormat = fmt }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { saveAsRingtone = !saveAsRingtone },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Zil Sesi Olarak Kaydet",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Ringtones klasörüne doğrudan aktarır",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = saveAsRingtone,
                                    onCheckedChange = { saveAsRingtone = it }
                                )
                            }
                        }

                        FfmpegStudioAction.CHANGE_SPEED -> {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            Text(
                                text = "Oynatma Hızı Çarpanı",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                STUDIO_SPEED_OPTIONS.forEach { spd ->
                                    StudioOptionChip(
                                        label = "${spd}x",
                                        selected = speedFactor == spd,
                                        onClick = { speedFactor = spd }
                                    )
                                }
                            }
                        }

                        FfmpegStudioAction.CROP_ASPECT -> {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                StudioAspectRatio.entries.forEach { ratio ->
                                    val selected = aspectRatio == ratio
                                    val rowBg by animateColorAsState(
                                        targetValue = if (selected) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHigh
                                        },
                                        animationSpec = tween(180),
                                        label = "crop_ratio_bg"
                                    )
                                    val rowFg by animateColorAsState(
                                        targetValue = if (selected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        animationSpec = tween(180),
                                        label = "crop_ratio_fg"
                                    )
                                    Surface(
                                        onClick = { aspectRatio = ratio },
                                        shape = RoundedCornerShape(10.dp),
                                        color = rowBg,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = ratio.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = rowFg
                                            )
                                            Icon(
                                                imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                contentDescription = null,
                                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        FfmpegStudioAction.MAKE_GIF -> {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            Text(
                                text = "Kare Hızı (FPS)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                STUDIO_GIF_FPS_OPTIONS.forEach { fps ->
                                    StudioOptionChip(
                                        label = "$fps FPS",
                                        selected = gifFps == fps,
                                        onClick = { gifFps = fps },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Text(
                                text = "Maksimum Genişlik",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                STUDIO_GIF_WIDTH_OPTIONS.forEach { widthPx ->
                                    StudioOptionChip(
                                        label = "${widthPx}px",
                                        selected = gifMaxWidth == widthPx,
                                        onClick = { gifMaxWidth = widthPx },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { useWebp = !useWebp },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "WebP Animasyon Olarak Kaydet",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "GIF yerine daha küçük dosya boyutlu WebP üretir",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = useWebp,
                                    onCheckedChange = { useWebp = it }
                                )
                            }
                        }

                        FfmpegStudioAction.MERGE_VIDEOS -> {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            if (mergeCandidates.isEmpty()) {
                                Text(
                                    text = "Birleştirilecek başka tamamlanmış video bulunamadı.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                                Text(
                                    text = "Eklenecek Videoları Seçin (${selectedMergeIds.size} seçili)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    mergeCandidates.take(8).forEach { candidate ->
                                        val checked = candidate.id in selectedMergeIds
                                        val rowBg by animateColorAsState(
                                            targetValue = if (checked) {
                                                MaterialTheme.colorScheme.primaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerHigh
                                            },
                                            animationSpec = tween(180),
                                            label = "merge_item_bg"
                                        )
                                        val rowFg by animateColorAsState(
                                            targetValue = if (checked) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                            animationSpec = tween(180),
                                            label = "merge_item_fg"
                                        )
                                        Surface(
                                            onClick = {
                                                if (checked) {
                                                    selectedMergeIds.remove(candidate.id)
                                                } else {
                                                    selectedMergeIds.add(candidate.id)
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = rowBg,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                    contentDescription = null,
                                                    tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = candidate.title,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = rowFg,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            Text(
                                text = "Bu işlem doğrudan seçili medya dosyası üzerinde optimize ayarlarla çalıştırılır.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                        }
                    }
                }
            }

            // İşlemi Başlat Butonu
            Button(
                onClick = {
                    val mergeUris = mergeCandidates
                        .filter { it.id in selectedMergeIds }
                        .mapNotNull {
                            it.savedUri?.takeIf { u -> u.isNotBlank() }
                                ?: it.savedPath?.takeIf { p -> p.isNotBlank() }?.let { p ->
                                    android.net.Uri.fromFile(java.io.File(p)).toString()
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
                        mergeSourceUris = mergeUris,
                        videoFormat = videoFormat,
                        imageFormat = imageFormat,
                        imageQuality = imageQuality
                    )
                    onRunStudio(task, selectedAction, options)
                },
                enabled = canExecute,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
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
                Text(
                    text = "Stüdyo İşlemini Başlat",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun StudioOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = tween(180),
        label = "studio_option_chip_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(180),
        label = "studio_option_chip_fg"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1
            )
        }
    }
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
