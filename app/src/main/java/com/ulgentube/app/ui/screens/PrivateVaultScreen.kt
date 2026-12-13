package com.ulgentube.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.ulgentube.app.player.MiniPlayerState
import com.ulgentube.app.ui.components.AppLockOverlay
import com.ulgentube.app.ui.components.DownloadItemCard
import com.ulgentube.app.ui.components.FfmpegStudioProSheet
import com.ulgentube.app.ui.components.PinFlowMode
import com.ulgentube.app.ui.components.PinSetupDialog
import com.ulgentube.app.ui.components.TaskThumbnailImage
import com.ulgentube.app.ui.components.bounceClick
import com.ulgentube.app.util.FormatUtils

private enum class VaultCategoryFilter(val label: String) {
    ALL("Tümü"),
    VIDEO("Video"),
    AUDIO("Müzik"),
    IMAGE("Görsel")
}

/**
 * Özel Kasa (Private Vault) tam ekran arayüzü.
 * Kilitliyken [AppLockOverlay] gösterir; açıldığında `.nomedia` altındaki gizli dosyaları yönetir.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivateVaultScreen(
    allDownloads: List<DownloadTask>,
    miniPlayerState: MiniPlayerState,
    isVaultUnlocked: Boolean,
    onUnlockVault: () -> Unit,
    onLockVault: () -> Unit,
    onClose: () -> Unit,
    onPlayAudio: (DownloadTask) -> Unit,
    onPreviewTask: (DownloadTask) -> Unit,
    onMoveTasksToVault: (List<String>) -> Unit,
    onRemoveTasksFromVault: (List<String>) -> Unit,
    onToggleVault: (String) -> Unit,
    onDeleteTask: (String, Boolean) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRunFfmpegStudioPro: (DownloadTask, FfmpegStudioAction, FfmpegStudioOptions) -> Unit = { _, _, _ -> },
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    if (!isVaultUnlocked) {
        BackHandler(onBack = onClose)
        AppLockOverlay(
            title = "Özel Kasa Kilitli",
            onUnlocked = onUnlockVault,
            onCancel = onClose
        )
        return
    }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(VaultCategoryFilter.ALL) }
    var isGridView by rememberSaveable { mutableStateOf(false) }
    var selectedTaskIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var pendingDeleteTaskId by remember { mutableStateOf<String?>(null) }
    var showBatchDeleteConfirm by remember { mutableStateOf(false) }
    var showAddSheet by remember { mutableStateOf(false) }
    var showPinChangeDialog by remember { mutableStateOf(false) }
    var studioProTask by remember { mutableStateOf<DownloadTask?>(null) }

    val isSelectionMode = selectedTaskIds.isNotEmpty()

    BackHandler {
        if (isSelectionMode) {
            selectedTaskIds = emptySet()
        } else {
            onClose()
        }
    }

    val vaultItems = remember(allDownloads) {
        allDownloads.filter { it.isInVault }
    }
    val candidateItems = remember(allDownloads) {
        allDownloads.filter { !it.isInVault && it.status == DownloadStatus.COMPLETED }
    }

    val totalVaultBytes = remember(vaultItems) {
        vaultItems.sumOf { it.fileSizeBytes.coerceAtLeast(0L) }
    }
    val videoCount = remember(vaultItems) { vaultItems.count { it.category == MediaCategory.VIDEO } }
    val audioCount = remember(vaultItems) { vaultItems.count { it.category == MediaCategory.AUDIO } }
    val imageCount = remember(vaultItems) { vaultItems.count { it.category == MediaCategory.IMAGE } }

    val filteredVaultItems = remember(vaultItems, selectedCategory, searchQuery) {
        val byCat = when (selectedCategory) {
            VaultCategoryFilter.ALL -> vaultItems
            VaultCategoryFilter.VIDEO -> vaultItems.filter { it.category == MediaCategory.VIDEO }
            VaultCategoryFilter.AUDIO -> vaultItems.filter { it.category == MediaCategory.AUDIO }
            VaultCategoryFilter.IMAGE -> vaultItems.filter { it.category == MediaCategory.IMAGE }
        }
        val query = searchQuery.trim()
        if (query.isBlank()) {
            byCat
        } else {
            byCat.filter { task ->
                task.title.contains(query, ignoreCase = true) ||
                    task.author?.contains(query, ignoreCase = true) == true ||
                    task.platform.displayName.contains(query, ignoreCase = true)
            }
        }
    }

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues()
        .calculateBottomPadding()
        .coerceAtLeast(24.dp)

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Üst Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Geri",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column {
                        Text(
                            text = "Özel Kasa",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "Gizli • .nomedia",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { showPinChangeDialog = true },
                        modifier = Modifier
                            .size(38.dp)
                            .bounceClick(pressedScale = 0.90f),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = "PIN Değiştir",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            onLockVault()
                            onClose()
                        },
                        modifier = Modifier.bounceClick(pressedScale = 0.94f),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Kasayı Kilitle",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Kilitle",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Kasa Özet Kartı (Hero Card)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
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
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            val sizeLabel = FormatUtils.formatBytes(totalVaultBytes).ifBlank { "0 B" }
                            Text(
                                text = "${vaultItems.size} Gizli Öğe • $sizeLabel",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$videoCount Video • $audioCount Müzik • $imageCount Görsel",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { showAddSheet = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Medya Ekle",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            onClick = { isGridView = !isGridView },
                            modifier = Modifier
                                .size(42.dp)
                                .bounceClick(pressedScale = 0.90f),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isGridView) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isGridView) {
                                        Icons.Rounded.ViewAgenda
                                    } else {
                                        Icons.Rounded.GridView
                                    },
                                    contentDescription = if (isGridView) "Liste Görünümü" else "Galeri Görünümü",
                                    tint = if (isGridView) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Arama Çubuğu
            if (vaultItems.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(44.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Kasada ara...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Temizle",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Kategori Filtreleri
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = VaultCategoryFilter.entries,
                        key = { it.name }
                    ) { filter ->
                        val isSelected = selectedCategory == filter
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = filter },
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

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Çoklu Seçim Çubuğu
            AnimatedVisibility(
                visible = isSelectionMode,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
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
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Seçimi Kapat",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "${selectedTaskIds.size} seçili",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val visibleIds = filteredVaultItems.map { it.id }.toSet()
                                    selectedTaskIds = if (visibleIds.isNotEmpty() && selectedTaskIds.containsAll(visibleIds)) {
                                        emptySet()
                                    } else {
                                        visibleIds
                                    }
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SelectAll,
                                    contentDescription = "Tümünü Seç",
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            TextButton(
                                onClick = {
                                    val targets = selectedTaskIds.toList()
                                    selectedTaskIds = emptySet()
                                    onRemoveTasksFromVault(targets)
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LockOpen,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Çıkar", style = MaterialTheme.typography.labelMedium)
                            }

                            IconButton(
                                onClick = { showBatchDeleteConfirm = true },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Sil",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // İçerik Alanı
            if (filteredVaultItems.isEmpty()) {
                VaultEmptyState(
                    isVaultCompletelyEmpty = vaultItems.isEmpty(),
                    hasCandidateItems = candidateItems.isNotEmpty(),
                    onAddMediaClick = { showAddSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = navBarBottom)
                )
            } else {
                AnimatedContent(
                    targetState = isGridView,
                    transitionSpec = {
                        (fadeIn(tween(220)) + scaleIn(initialScale = 0.97f, animationSpec = tween(220))) togetherWith
                            fadeOut(tween(140))
                    },
                    label = "vault_list_or_grid",
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { gridMode ->
                    if (gridMode) {
                        val gridRows = remember(filteredVaultItems) {
                            filteredVaultItems.chunked(2)
                        }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                top = 4.dp,
                                bottom = navBarBottom + 20.dp
                            ),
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
                                                } else if (task.category == MediaCategory.AUDIO) {
                                                    onPlayAudio(task)
                                                } else {
                                                    onPreviewTask(task)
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
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                top = 4.dp,
                                bottom = navBarBottom + 20.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = filteredVaultItems,
                                key = { it.id }
                            ) { task ->
                                val isPlayingHere = miniPlayerState.currentTask?.id == task.id &&
                                    miniPlayerState.isPlaying
                                DownloadItemCard(
                                    task = task,
                                    onCancel = {},
                                    onRetry = {},
                                    onDelete = { pendingDeleteTaskId = it },
                                    onOpen = { openDownloadedFile(context, it) },
                                    onShare = { shareDownloadedFile(context, it) },
                                    isPlayingInMiniPlayer = isPlayingHere,
                                    onPlayAudio = { audioTask -> onPlayAudio(audioTask) },
                                    onPreviewMedia = onPreviewTask,
                                    onOpenStudio = { videoTask -> studioProTask = videoTask },
                                    onToggleFavorite = onToggleFavorite,
                                    onToggleVault = onToggleVault,
                                    isSelectionMode = isSelectionMode,
                                    isSelected = task.id in selectedTaskIds,
                                    onLongPress = { id -> selectedTaskIds = selectedTaskIds + id },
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
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddToVaultBottomSheet(
            candidateTasks = candidateItems,
            onConfirmMove = { ids ->
                showAddSheet = false
                onMoveTasksToVault(ids)
            },
            onDismiss = { showAddSheet = false }
        )
    }

    if (showPinChangeDialog) {
        PinSetupDialog(
            mode = PinFlowMode.CHANGE,
            onSuccess = {
                showPinChangeDialog = false
                onShowMessage("PIN kodu başarıyla güncellendi.")
            },
            onDismiss = { showPinChangeDialog = false }
        )
    }

    if (showBatchDeleteConfirm && selectedTaskIds.isNotEmpty()) {
        DeleteDownloadConfirmDialog(
            onDeleteWithFile = {
                val targets = selectedTaskIds.toList()
                showBatchDeleteConfirm = false
                selectedTaskIds = emptySet()
                targets.forEach { onDeleteTask(it, true) }
            },
            onDeleteHistoryOnly = {
                val targets = selectedTaskIds.toList()
                showBatchDeleteConfirm = false
                selectedTaskIds = emptySet()
                targets.forEach { onDeleteTask(it, false) }
            },
            onDismiss = { showBatchDeleteConfirm = false }
        )
    }

    val targetDeleteId = pendingDeleteTaskId
    if (targetDeleteId != null) {
        DeleteDownloadConfirmDialog(
            onDeleteWithFile = {
                pendingDeleteTaskId = null
                onDeleteTask(targetDeleteId, true)
            },
            onDeleteHistoryOnly = {
                pendingDeleteTaskId = null
                onDeleteTask(targetDeleteId, false)
            },
            onDismiss = { pendingDeleteTaskId = null }
        )
    }

    val activeProTask = studioProTask
    if (activeProTask != null) {
        val vaultVideos = remember(vaultItems) {
            vaultItems.filter { it.category == MediaCategory.VIDEO }
        }
        FfmpegStudioProSheet(
            task = activeProTask,
            allVideoTasks = vaultVideos,
            onRunStudio = { targetTask, action, options ->
                studioProTask = null
                onRunFfmpegStudioPro(targetTask, action, options)
            },
            onDismiss = { studioProTask = null }
        )
    }
}

@Composable
private fun VaultEmptyState(
    isVaultCompletelyEmpty: Boolean,
    hasCandidateItems: Boolean,
    onAddMediaClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Text(
                text = if (isVaultCompletelyEmpty) "Özel Kasa Boş" else "Eşleşen Öğe Yok",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (isVaultCompletelyEmpty) {
                    "Kasaya taşıdığınız video, müzik ve görseller sistem galerisinden gizlenir (.nomedia) ve yalnızca PIN veya biyometri ile açılır."
                } else {
                    "Seçili filtre veya arama kriteriyle eşleşen bir kasa öğesi bulunamadı."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (isVaultCompletelyEmpty && hasCandidateItems) {
                Button(
                    onClick = onAddMediaClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "İndirmelerden Medya Ekle",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddToVaultBottomSheet(
    candidateTasks: List<DownloadTask>,
    onConfirmMove: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    val filtered = remember(candidateTasks, query) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) {
            candidateTasks
        } else {
            candidateTasks.filter {
                it.title.contains(trimmed, ignoreCase = true) ||
                    it.platform.displayName.contains(trimmed, ignoreCase = true)
            }
        }
    }

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues()
        .calculateBottomPadding()
        .coerceAtLeast(24.dp)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = navBarBottom + 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kasaya Medya Ekle",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Seçilen dosyalar galeriden gizlenip kasaya taşınır",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (filtered.isNotEmpty()) {
                    OutlinedButton(
                        onClick = {
                            val allIds = filtered.map { it.id }.toSet()
                            selectedIds = if (selectedIds.containsAll(allIds)) {
                                emptySet()
                            } else {
                                allIds
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (selectedIds.containsAll(filtered.map { it.id }.toSet()) && filtered.isNotEmpty()) {
                                "Temizle"
                            } else {
                                "Tümünü Seç"
                            },
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            if (candidateTasks.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (query.isEmpty()) {
                                Text(
                                    text = "İndirmelerde ara...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (candidateTasks.isEmpty()) {
                            "Kasaya eklenebilecek tamamlanmış bir indirme bulunmuyor."
                        } else {
                            "Aramanızla eşleşen bir indirme bulunamadı."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = filtered,
                        key = { it.id }
                    ) { task ->
                        val isChecked = task.id in selectedIds
                        val sizeStr = FormatUtils.formatBytes(task.fileSizeBytes)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isChecked) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = if (isChecked) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                            } else {
                                null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedIds = if (isChecked) {
                                        selectedIds - task.id
                                    } else {
                                        selectedIds + task.id
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                    contentAlignment = Alignment.Center
                                ) {
                                    TaskThumbnailImage(
                                        task = task,
                                        modifier = Modifier.fillMaxSize(),
                                        iconSize = 20.dp
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val categoryLabel = when (task.category) {
                                        MediaCategory.VIDEO -> "Video"
                                        MediaCategory.AUDIO -> "Müzik"
                                        MediaCategory.IMAGE -> "Görsel"
                                    }
                                    Text(
                                        text = listOfNotNull(
                                            categoryLabel,
                                            task.platform.displayName,
                                            sizeStr.takeIf { it.isNotBlank() }
                                        ).joinToString(" • "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        selectedIds = if (checked) {
                                            selectedIds + task.id
                                        } else {
                                            selectedIds - task.id
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = MaterialTheme.colorScheme.primary,
                                        checkmarkColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { onConfirmMove(selectedIds.toList()) },
                enabled = selectedIds.isNotEmpty(),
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
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (selectedIds.isEmpty()) {
                        "Taşınacak Medya Seçin"
                    } else {
                        "Seçilenleri Kasaya Taşı (${selectedIds.size})"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
