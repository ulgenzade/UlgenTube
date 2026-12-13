package com.ulgentube.app.ui.screens

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ulgentube.app.domain.model.DownloadStatus
import com.ulgentube.app.domain.model.DownloadTask
import com.ulgentube.app.domain.model.FfmpegStudioAction
import com.ulgentube.app.domain.model.FfmpegStudioOptions
import com.ulgentube.app.domain.model.MediaCategory
import com.ulgentube.app.domain.model.PlatformType
import com.ulgentube.app.player.MiniPlayerState
import com.ulgentube.app.ui.components.DownloadItemCard
import com.ulgentube.app.ui.components.FfmpegStudioProSheet
import com.ulgentube.app.ui.components.TaskThumbnailImage
import com.ulgentube.app.ui.components.bounceClick
import com.ulgentube.app.ui.theme.AmberWarning
import com.ulgentube.app.util.FormatUtils
import com.ulgentube.app.util.MediaUriHelper
import java.util.Locale

private enum class DownloadFilter(val label: String) {
    ALL("Tümü"),
    ACTIVE("Aktif"),
    VIDEO("Video"),
    AUDIO("Müzik"),
    IMAGE("Görsel"),
    FAVORITES("Favoriler")
}

private enum class DownloadSort(val label: String) {
    NEWEST("En Yeni"),
    OLDEST("En Eski"),
    LARGEST("En Büyük"),
    TITLE_ASC("A → Z")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsScreen(
    downloads: List<DownloadTask>,
    miniPlayerState: MiniPlayerState,
    studioBusy: Boolean,
    onCancel: (String) -> Unit,
    onRetry: (String) -> Unit,
    onDelete: (String, Boolean) -> Unit,
    onClearCompleted: () -> Unit,
    onPlayAudio: (DownloadTask) -> Unit,
    onPreviewMedia: (DownloadTask) -> Unit,
    onRunFfmpegStudioPro: (DownloadTask, FfmpegStudioAction, FfmpegStudioOptions) -> Unit = { _, _, _ -> },
    onPlayAudioQueue: (List<DownloadTask>) -> Unit = {},
    onToggleFavorite: (String) -> Unit = {},
    onToggleVault: (String) -> Unit = {},
    onOpenVault: () -> Unit = {},
    onPause: ((String) -> Unit)? = null,
    onPauseAll: (() -> Unit)? = null,
    onResumeAll: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedFilter by rememberSaveable { mutableStateOf(DownloadFilter.ALL) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedSort by rememberSaveable { mutableStateOf(DownloadSort.NEWEST) }
    var isGridView by rememberSaveable { mutableStateOf(false) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    var pendingDeleteTaskId by remember { mutableStateOf<String?>(null) }
    var selectedTaskIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showBatchDeleteConfirm by remember { mutableStateOf(false) }
    val isSelectionMode = selectedTaskIds.isNotEmpty()
    var studioProTask by remember { mutableStateOf<DownloadTask?>(null) }

    val galleryMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri).orEmpty().lowercase()
            val displayName = uri.lastPathSegment
                ?.substringAfterLast('/')
                ?.substringAfterLast(':')
                ?.takeIf { it.isNotBlank() }
                ?: "Galeri Medyası"
            val extFromName = displayName.substringAfterLast('.', "").lowercase()
            val detectedCategory = when {
                mime.startsWith("image/") || extFromName in setOf("jpg", "jpeg", "png", "webp", "bmp", "gif", "avif", "heic") ->
                    MediaCategory.IMAGE
                mime.startsWith("audio/") || extFromName in setOf("mp3", "m4a", "aac", "flac", "wav", "opus", "ogg") ->
                    MediaCategory.AUDIO
                else -> MediaCategory.VIDEO
            }
            val defaultExt = when (detectedCategory) {
                MediaCategory.IMAGE -> extFromName.ifBlank { "jpg" }
                MediaCategory.AUDIO -> extFromName.ifBlank { "mp3" }
                MediaCategory.VIDEO -> extFromName.ifBlank { "mp4" }
            }
            studioProTask = DownloadTask(
                id = "gallery_${uri.hashCode()}_${System.currentTimeMillis()}",
                url = uri.toString(),
                title = displayName.substringBeforeLast('.', displayName),
                author = null,
                thumbnailUrl = null,
                platform = PlatformType.OTHER,
                category = detectedCategory,
                formatLabel = "Cihaz Medyası",
                fileName = "ulgentube_studio.$defaultExt",
                targetExtension = defaultExt,
                savedUri = uri.toString(),
                status = DownloadStatus.COMPLETED
            )
        }
    }

    val visiblePublicDownloads = remember(downloads) {
        downloads.filter { !it.isInVault }
    }

    val hasCompleted = remember(visiblePublicDownloads) {
        visiblePublicDownloads.any { it.status == DownloadStatus.COMPLETED }
    }

    val completedVideoTasks = remember(visiblePublicDownloads) {
        visiblePublicDownloads.filter {
            it.status == DownloadStatus.COMPLETED && it.category == MediaCategory.VIDEO
        }
    }

    val completedAudioTasks = remember(visiblePublicDownloads) {
        visiblePublicDownloads.filter {
            it.status == DownloadStatus.COMPLETED && it.category == MediaCategory.AUDIO
        }
    }

    val vaultCount = remember(downloads) { downloads.count { it.isInVault } }

    val filteredDownloads = remember(downloads, selectedFilter, searchQuery, selectedSort) {
        val byCategory = when (selectedFilter) {
            DownloadFilter.ALL -> downloads.filter { !it.isInVault }
            DownloadFilter.ACTIVE -> downloads.filter {
                !it.isInVault && (
                    it.status == DownloadStatus.QUEUED ||
                        it.status == DownloadStatus.DOWNLOADING ||
                        it.status == DownloadStatus.PAUSED ||
                        it.status == DownloadStatus.MERGING
                    )
            }
            DownloadFilter.VIDEO -> downloads.filter { !it.isInVault && it.category == MediaCategory.VIDEO }
            DownloadFilter.AUDIO -> downloads.filter { !it.isInVault && it.category == MediaCategory.AUDIO }
            DownloadFilter.IMAGE -> downloads.filter { !it.isInVault && it.category == MediaCategory.IMAGE }
            DownloadFilter.FAVORITES -> downloads.filter { !it.isInVault && it.isFavorite }
        }

        val query = searchQuery.trim().lowercase(Locale.getDefault())
        val byQuery = if (query.isEmpty()) {
            byCategory
        } else {
            byCategory.filter { task ->
                task.title.lowercase(Locale.getDefault()).contains(query) ||
                    (task.author?.lowercase(Locale.getDefault())?.contains(query) == true) ||
                    task.platform.displayName.lowercase(Locale.getDefault()).contains(query)
            }
        }

        when (selectedSort) {
            DownloadSort.NEWEST -> byQuery.sortedByDescending { it.createdAt }
            DownloadSort.OLDEST -> byQuery.sortedBy { it.createdAt }
            DownloadSort.LARGEST -> byQuery.sortedByDescending { it.fileSizeBytes }
            DownloadSort.TITLE_ASC -> byQuery.sortedBy { it.title.lowercase(Locale.getDefault()) }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 12.dp)
    ) {
        // Çoklu Seçim Üst Çubuğu <-> Canlı Depolama Çubuğu
        AnimatedContent(
            targetState = isSelectionMode,
            transitionSpec = {
                (fadeIn(tween(220)) + expandVertically(tween(220))) togetherWith
                    (fadeOut(tween(160)) + shrinkVertically(tween(180)))
            },
            label = "top_bar_selection_storage"
        ) { selectionActive ->
            if (selectionActive) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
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
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(
                                    onClick = { selectedTaskIds = emptySet() },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Seçimi Kapat",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = "${selectedTaskIds.size} seçildi",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                TextButton(
                                    onClick = {
                                        selectedTaskIds = if (selectedTaskIds.size == filteredDownloads.size) {
                                            emptySet()
                                        } else {
                                            filteredDownloads.map { it.id }.toSet()
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (selectedTaskIds.size == filteredDownloads.size) "Kaldır" else "Tümü",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        selectedTaskIds.forEach { id -> onToggleVault(id) }
                                        selectedTaskIds = emptySet()
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Özel Kasaya Taşı",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { showBatchDeleteConfirm = true },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteForever,
                                        contentDescription = "Seçilenleri Sil",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            } else {
                // Canlı Depolama Çubuğu (Kalan boş alan + UlgenTube toplam boyut)
                val storageSnapshot = remember(downloads.size) {
                    runCatching {
                        val stat = android.os.StatFs(android.os.Environment.getDataDirectory().path)
                        val freeBytes = stat.availableBytes
                        val totalBytes = stat.totalBytes.coerceAtLeast(1L)
                        val appUsedBytes = downloads
                            .filter { it.status == DownloadStatus.COMPLETED && it.fileSizeBytes > 0L }
                            .sumOf { it.fileSizeBytes }
                        Triple(freeBytes, totalBytes, appUsedBytes)
                    }.getOrNull()
                }
                if (storageSnapshot != null) {
                    val (freeBytes, totalBytes, appUsedBytes) = storageSnapshot
                    val usedFraction = ((totalBytes - freeBytes).toFloat() / totalBytes.toFloat()).coerceIn(0.02f, 1f)
                    val animatedUsedFraction by animateFloatAsState(
                        targetValue = usedFraction,
                        animationSpec = tween(durationMillis = 450),
                        label = "storage_used_fraction"
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(top = 8.dp, bottom = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "UlgenTube: ${com.ulgentube.app.util.FormatUtils.formatBytes(appUsedBytes).ifBlank { "0 B" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Boş alan: ${com.ulgentube.app.util.FormatUtils.formatBytes(freeBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LinearProgressIndicator(
                            progress = { animatedUsedFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                    }
                }
            }
        }

        // Üst Başlık, FFmpeg Stüdyo ve Temizle Butonu
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "İndirmelerim",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${downloads.size} öğe kayıtlı",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val activeRunningCount = visiblePublicDownloads.count {
                it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.QUEUED
            }
            val pausedCount = visiblePublicDownloads.count { it.status == DownloadStatus.PAUSED }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (activeRunningCount > 0 && onPauseAll != null) {
                    Surface(
                        onClick = onPauseAll,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = "Tümünü Duraklat",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Duraklat",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                } else if (pausedCount > 0 && onResumeAll != null) {
                    Surface(
                        onClick = onResumeAll,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Tümünü Devam Ettir",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Devam Et",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Surface(
                    onClick = {
                        if (!studioBusy) {
                            galleryMediaPicker.launch(arrayOf("video/*", "image/*", "audio/*"))
                        }
                    },
                    modifier = Modifier.bounceClick(pressedScale = 0.94f),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (studioBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AutoFixHigh,
                                contentDescription = "Stüdyo ve Format Dönüştürücü",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "Stüdyo",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Özel Kasa Giriş Butonu
                Surface(
                    onClick = onOpenVault,
                    modifier = Modifier.bounceClick(pressedScale = 0.94f),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Özel Kasa",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (vaultCount > 0) "Kasa ($vaultCount)" else "Kasa",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Liste / 2 Sütunlu Galeri Görünüm Değiştirici
                Surface(
                    onClick = { isGridView = !isGridView },
                    modifier = Modifier
                        .size(36.dp)
                        .bounceClick(pressedScale = 0.90f),
                    shape = CircleShape,
                    color = if (isGridView) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AnimatedContent(
                            targetState = isGridView,
                            transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(110)) },
                            label = "downloads_view_toggle_icon"
                        ) { gridActive ->
                            Icon(
                                imageVector = if (gridActive) {
                                    Icons.Rounded.ViewAgenda
                                } else {
                                    Icons.Rounded.GridView
                                },
                                contentDescription = if (gridActive) "Liste Görünümü" else "Galeri Görünümü",
                                tint = if (gridActive) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (hasCompleted) {
                    IconButton(
                        onClick = onClearCompleted,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Tamamlananları Temizle",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Arama Çubuğu ve Sıralama Menüsü (Tek Temiz 48.dp Yükseklik, 10.dp Aralıklı)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Başlık, kanal veya platform ara...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Aramayı Temizle",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Box {
                Surface(
                    onClick = { sortMenuExpanded = true },
                    modifier = Modifier
                        .height(48.dp)
                        .bounceClick(pressedScale = 0.94f),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = "Sırala",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = selectedSort.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = { sortMenuExpanded = false }
                ) {
                    DownloadSort.entries.forEach { sortOption ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = sortOption.label,
                                    fontWeight = if (sortOption == selectedSort) {
                                        FontWeight.SemiBold
                                    } else {
                                        FontWeight.Normal
                                    },
                                    color = if (sortOption == selectedSort) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            },
                            onClick = {
                                selectedSort = sortOption
                                sortMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Minimal Filtre Çipleri
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = DownloadFilter.entries,
                key = { it.name }
            ) { filter ->
                val isSelected = selectedFilter == filter
                FilterChip(
                    selected = isSelected,
                    modifier = Modifier.bounceClick(pressedScale = 0.94f),
                    onClick = { selectedFilter = filter },
                    leadingIcon = when (filter) {
                        DownloadFilter.FAVORITES -> {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else AmberWarning,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        else -> null
                    },
                    label = {
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    },
                    shape = CircleShape,
                    border = null,
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        // Ses kategorisi için "Tüm Sesleri Kuyrukta Çal" butonu
        AnimatedVisibility(
            visible = selectedFilter == DownloadFilter.AUDIO && completedAudioTasks.isNotEmpty(),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onPlayAudioQueue(completedAudioTasks) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tüm Sesleri Kuyrukta Çal (${completedAudioTasks.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val listViewMode = if (filteredDownloads.isEmpty()) 0 else 1

        AnimatedContent(
            targetState = listViewMode,
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(initialScale = 0.98f, animationSpec = tween(220))) togetherWith
                    fadeOut(tween(150))
            },
            label = "downloads_list_state",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { mode ->
            when (mode) {
                0 -> {
                    EmptyDownloadsPlaceholder(
                        filter = selectedFilter,
                        hasSearchQuery = searchQuery.isNotBlank(),
                        modifier = Modifier.fillMaxSize()
                    )
                }

                else -> {
                    AnimatedContent(
                        targetState = isGridView,
                        transitionSpec = {
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.97f, animationSpec = tween(220))) togetherWith
                                fadeOut(tween(140))
                        },
                        label = "downloads_list_or_grid",
                        modifier = Modifier.fillMaxSize()
                    ) { gridMode ->
                        if (gridMode) {
                            val gridRows = remember(filteredDownloads) {
                                filteredDownloads.chunked(2)
                            }
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = gridRows,
                                    key = { row -> row.joinToString("_") { it.id } }
                                ) { rowTasks ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animateItem(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        rowTasks.forEach { task ->
                                            val isPlayingHere = miniPlayerState.currentTask?.id == task.id &&
                                                miniPlayerState.isPlaying
                                            MediaGalleryGridCard(
                                                task = task,
                                                isPlayingInMiniPlayer = isPlayingHere,
                                                isSelectionMode = isSelectionMode,
                                                isSelected = task.id in selectedTaskIds,
                                                onPrimaryClick = {
                                                    if (isSelectionMode) {
                                                        selectedTaskIds = if (task.id in selectedTaskIds) {
                                                            selectedTaskIds - task.id
                                                        } else {
                                                            selectedTaskIds + task.id
                                                        }
                                                    } else if (task.status == DownloadStatus.COMPLETED) {
                                                        when (task.category) {
                                                            MediaCategory.AUDIO -> onPlayAudio(task)
                                                            MediaCategory.VIDEO, MediaCategory.IMAGE -> onPreviewMedia(task)
                                                        }
                                                    } else if (task.status == DownloadStatus.FAILED || task.status == DownloadStatus.CANCELLED) {
                                                        onRetry(task.id)
                                                    }
                                                },
                                                onLongPress = {
                                                    selectedTaskIds = selectedTaskIds + task.id
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (rowTasks.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }

                                item(key = "downloads_grid_bottom_space") {
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = filteredDownloads,
                                    key = { it.id }
                                ) { task ->
                                    val isPlayingHere = miniPlayerState.currentTask?.id == task.id &&
                                        miniPlayerState.isPlaying
                                    DownloadItemCard(
                                        task = task,
                                        onCancel = onCancel,
                                        onRetry = onRetry,
                                        onDelete = { pendingDeleteTaskId = it },
                                        onOpen = { openDownloadedFile(context, it) },
                                        onShare = { shareDownloadedFile(context, it) },
                                        onPause = onPause,
                                        isPlayingInMiniPlayer = isPlayingHere,
                                        onPlayAudio = { audioTask -> onPlayAudio(audioTask) },
                                        onPreviewMedia = onPreviewMedia,
                                        onOpenStudio = { videoTask ->
                                            studioProTask = videoTask
                                        },
                                        onToggleFavorite = onToggleFavorite,
                                        onToggleVault = onToggleVault,
                                        isSelectionMode = isSelectionMode,
                                        isSelected = task.id in selectedTaskIds,
                                        onLongPress = { id ->
                                            selectedTaskIds = selectedTaskIds + id
                                        },
                                        onToggleSelect = { id ->
                                            selectedTaskIds = if (id in selectedTaskIds) {
                                                selectedTaskIds - id
                                            } else {
                                                selectedTaskIds + id
                                            }
                                        },
                                        modifier = Modifier.animateItem()
                                    )
                                }

                                item(key = "downloads_bottom_space") {
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBatchDeleteConfirm && selectedTaskIds.isNotEmpty()) {
        DeleteDownloadConfirmDialog(
            onDeleteWithFile = {
                val targets = selectedTaskIds.toList()
                showBatchDeleteConfirm = false
                selectedTaskIds = emptySet()
                targets.forEach { onDelete(it, true) }
            },
            onDeleteHistoryOnly = {
                val targets = selectedTaskIds.toList()
                showBatchDeleteConfirm = false
                selectedTaskIds = emptySet()
                targets.forEach { onDelete(it, false) }
            },
            onDismiss = { showBatchDeleteConfirm = false }
        )
    }

    // Gerçek Dosya Silme Onay Diyaloğu
    val targetDeleteId = pendingDeleteTaskId
    if (targetDeleteId != null) {
        DeleteDownloadConfirmDialog(
            onDeleteWithFile = {
                pendingDeleteTaskId = null
                onDelete(targetDeleteId, true)
            },
            onDeleteHistoryOnly = {
                pendingDeleteTaskId = null
                onDelete(targetDeleteId, false)
            },
            onDismiss = { pendingDeleteTaskId = null }
        )
    }

    // FFmpeg Stüdyo Pro BottomSheet (İndirilen Görevler İçin)
    val activeProTask = studioProTask
    if (activeProTask != null) {
        FfmpegStudioProSheet(
            task = activeProTask,
            allVideoTasks = completedVideoTasks,
            onRunStudio = { targetTask, action, options ->
                studioProTask = null
                onRunFfmpegStudioPro(targetTask, action, options)
            },
            onDismiss = { studioProTask = null }
        )
    }
}

/**
 * Hem [DownloadsScreen] hem [HomeScreen] tarafından kullanılan gerçek dosya silme onay diyaloğu.
 */
@Composable
internal fun DeleteDownloadConfirmDialog(
    onDeleteWithFile: () -> Unit,
    onDeleteHistoryOnly: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.DeleteForever,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = "İndirmeyi Sil",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = "Bu öğeyi yalnızca uygulama geçmişinden mi kaldırmak istersiniz, yoksa cihaz depolamasından da kalıcı olarak silinsin mi?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onDeleteWithFile,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(
                        text = "Cihazdan da Sil",
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("İptal")
                    }
                    TextButton(
                        onClick = onDeleteHistoryOnly,
                        modifier = Modifier.weight(1.4f)
                    ) {
                        Text(
                            text = "Sadece Geçmişten Sil",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun EmptyDownloadsPlaceholder(
    filter: DownloadFilter,
    hasSearchQuery: Boolean,
    modifier: Modifier = Modifier
) {
    val message = if (hasSearchQuery) {
        "Aramanızla eşleşen bir indirme bulunamadı."
    } else {
        when (filter) {
            DownloadFilter.ALL -> "Henüz indirilen bir medya yok.\nAna sayfadan bağlantı yapıştırın veya başka bir uygulamadan paylaşın."
            DownloadFilter.ACTIVE -> "Şu anda devam eden bir indirme yok."
            DownloadFilter.VIDEO -> "İndirilmiş video bulunamadı."
            DownloadFilter.AUDIO -> "İndirilmiş müzik bulunamadı."
            DownloadFilter.IMAGE -> "İndirilmiş görsel bulunamadı."
            DownloadFilter.FAVORITES -> "Henüz favorilere eklenen bir medya yok.\nKartlardaki yıldız ikonuna dokunarak ekleyebilirsiniz."
        }
    }

    Box(
        modifier = modifier.padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.DownloadDone,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.size(64.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * İndirilen dosyayı uygun sistem uygulaması ile güvenli şekilde açar.
 */
internal fun openDownloadedFile(context: Context, task: DownloadTask) {
    val uri = MediaUriHelper.resolveTaskUri(context, task)
    if (uri == null) {
        Toast.makeText(context, "Dosya konumuna erişilemedi.", Toast.LENGTH_SHORT).show()
        return
    }

    val mimeType = MediaUriHelper.resolveMimeType(task.category)
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mimeType)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    runCatching {
        context.startActivity(Intent.createChooser(intent, "Dosyayı Aç"))
    }.onFailure {
        Toast.makeText(
            context,
            "Bu dosyayı açabilecek bir uygulama bulunamadı.",
            Toast.LENGTH_SHORT
        ).show()
    }
}

/**
 * İndirilen dosyayı sistem paylaşım menüsü üzerinden güvenli şekilde paylaşır.
 */
internal fun shareDownloadedFile(context: Context, task: DownloadTask) {
    val uri = MediaUriHelper.resolveTaskUri(context, task)
    if (uri == null) {
        Toast.makeText(context, "Paylaşılacak dosya bulunamadı.", Toast.LENGTH_SHORT).show()
        return
    }

    val mimeType = MediaUriHelper.resolveMimeType(task.category)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TITLE, task.title)
        clipData = ClipData.newRawUri(task.title, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    runCatching {
        context.startActivity(Intent.createChooser(intent, "Medyayı Paylaş"))
    }.onFailure {
        Toast.makeText(
            context,
            "Paylaşım menüsü açılamadı.",
            Toast.LENGTH_SHORT
        ).show()
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MediaGalleryGridCard(
    task: DownloadTask,
    isPlayingInMiniPlayer: Boolean,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    onPrimaryClick: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = task.status == DownloadStatus.QUEUED ||
        task.status == DownloadStatus.DOWNLOADING ||
        task.status == DownloadStatus.MERGING
    val badgeText = remember(task.status, task.progress, task.formatLabel, task.targetExtension) {
        when {
            isActive -> "%${task.progress.toInt().coerceIn(0, 100)}"
            task.status == DownloadStatus.FAILED -> "Hata"
            else -> task.formatLabel.substringBefore(" • ").trim().ifBlank {
                task.targetExtension.uppercase()
            }
        }
    }
    val sizeStr = remember(task.fileSizeBytes) { FormatUtils.formatBytes(task.fileSizeBytes) }
    val subMeta = remember(task.platform, sizeStr) {
        listOfNotNull(task.platform.displayName, sizeStr.takeIf { it.isNotBlank() }).joinToString(" · ")
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = if (isSelected) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        },
        modifier = modifier.bounceClick(pressedScale = 0.96f)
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
                    .height(112.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                TaskThumbnailImage(
                    task = task,
                    modifier = Modifier.fillMaxSize(),
                    iconSize = 28.dp
                )

                Surface(
                    shape = CircleShape,
                    color = if (isActive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.Black.copy(alpha = 0.65f)
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) MaterialTheme.colorScheme.onPrimary else Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }

                if (task.status == DownloadStatus.COMPLETED &&
                    (task.category == MediaCategory.VIDEO || task.category == MediaCategory.AUDIO) &&
                    !isSelectionMode
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.58f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlayingInMiniPlayer) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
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
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subMeta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
