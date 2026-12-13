package com.ulgentube.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ulgentube.app.domain.model.DownloadTask
import com.ulgentube.app.domain.model.EqualizerPreset
import com.ulgentube.app.engine.LrcLyricsFetcher
import com.ulgentube.app.player.MiniAudioPlayerManager
import com.ulgentube.app.player.MiniPlayerState
import com.ulgentube.app.util.FormatUtils

/**
 * Uygulama alt gezinme çubuğunun hemen üstünde beliren kompakt dahili mini müzik çalar.
 * Kuyruk ileri/geri, karışık çalma, tekrar modu, 5-bant ekolayzer ve senkronize LRC söz görüntüleyici içerir.
 */
@Composable
fun MiniPlayerBar(
    state: MiniPlayerState,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
    onPlayNext: () -> Unit = {},
    onPlayPrevious: () -> Unit = {},
    onToggleShuffle: () -> Unit = {},
    onCycleRepeatMode: () -> Unit = {},
    onSelectEqualizerPreset: (EqualizerPreset) -> Unit = {},
    onFetchLyrics: (DownloadTask) -> Unit = {},
    isFetchingLyrics: Boolean = false,
    lyricsOverride: String? = null
) {
    val task = state.currentTask
    var showEqualizerDialog by remember { mutableStateOf(false) }
    var showLyricsDialog by remember { mutableStateOf(false) }

    AnimatedVisibility(
        visible = task != null,
        enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
        modifier = modifier
    ) {
        if (task != null) {
            val durationMs = state.durationMs.coerceAtLeast(0L)
            val positionMs = state.positionMs.coerceIn(0L, durationMs.coerceAtLeast(1L))
            var draggingFraction by remember(task.id) { mutableStateOf<Float?>(null) }

            val currentFraction = draggingFraction ?: if (durationMs > 0L) {
                (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }

            val displayedPosSec = if (draggingFraction != null && durationMs > 0L) {
                ((draggingFraction!! * durationMs).toLong() / 1000L)
            } else {
                positionMs / 1000L
            }
            val totalDurSec = durationMs / 1000L

            val timeText = remember(displayedPosSec, totalDurSec, state.isBackgroundVideoAudio) {
                val posStr = FormatUtils.formatDuration(displayedPosSec).ifBlank { "00:00" }
                val durStr = FormatUtils.formatDuration(totalDurSec).ifBlank { "--:--" }
                if (state.isBackgroundVideoAudio) {
                    "Arka Plan Ses • $posStr / $durStr"
                } else {
                    "$posStr / $durStr"
                }
            }

            val hasQueueControls = state.queue.size > 1

            val shuffleTint by animateColorAsState(
                targetValue = if (state.shuffleEnabled) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = tween(durationMillis = 200),
                label = "shuffle_tint"
            )
            val repeatTint by animateColorAsState(
                targetValue = if (state.repeatMode != MiniAudioPlayerManager.REPEAT_MODE_OFF) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = tween(durationMillis = 200),
                label = "repeat_tint"
            )
            val eqTint by animateColorAsState(
                targetValue = if (state.equalizerPreset != EqualizerPreset.FLAT) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = tween(durationMillis = 200),
                label = "eq_tint"
            )
            val lyricsTint by animateColorAsState(
                targetValue = if (!(lyricsOverride ?: task.lyricsText).isNullOrBlank()) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = tween(durationMillis = 200),
                label = "lyrics_tint"
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 6.dp)
                ) {
                    // Üst satır: Kapak + Başlık + Önceki / Oynat-Duraklat / Sonraki / Kapat
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            contentAlignment = Alignment.Center
                        ) {
                            TaskThumbnailImage(
                                task = task,
                                modifier = Modifier.fillMaxSize(),
                                iconSize = 22.dp
                            )
                            if (state.isBackgroundVideoAudio) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(2.dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Headphones,
                                        contentDescription = "Arka plan ses",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // Ana Oynatma Kontrolleri: Önceki / Oynat-Duraklat / Sonraki / Kapat
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = onPlayPrevious,
                                modifier = Modifier
                                    .size(36.dp)
                                    .bounceClick(pressedScale = 0.88f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = "Önceki Parça",
                                    tint = if (hasQueueControls || positionMs > 3_000L) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    },
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            IconButton(
                                onClick = onTogglePlayPause,
                                modifier = Modifier
                                    .size(40.dp)
                                    .bounceClick(pressedScale = 0.88f)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            ) {
                                AnimatedContent(
                                    targetState = state.isPlaying,
                                    transitionSpec = {
                                        (scaleIn(
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            )
                                        ) + fadeIn(tween(140))) togetherWith
                                            (scaleOut(tween(100)) + fadeOut(tween(100)))
                                    },
                                    label = "mini_player_play_pause"
                                ) { playing ->
                                    Icon(
                                        imageVector = if (playing) {
                                            Icons.Rounded.Pause
                                        } else {
                                            Icons.Rounded.PlayArrow
                                        },
                                        contentDescription = if (playing) "Duraklat" else "Oynat",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = onPlayNext,
                                modifier = Modifier
                                    .size(36.dp)
                                    .bounceClick(pressedScale = 0.88f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = "Sonraki Parça",
                                    tint = if (hasQueueControls) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    },
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            IconButton(
                                onClick = onStop,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Çaları Kapat",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // İkincil yardımcı araç satırı: Kuyruk bilgisi + Karıştır, Tekrarla, Ekolayzer, Sözler
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val queueLabel = if (state.queue.size > 1 && state.currentIndex >= 0) {
                            "${state.currentIndex + 1} / ${state.queue.size}"
                        } else if (state.equalizerPreset != EqualizerPreset.FLAT) {
                            "EQ: ${state.equalizerPreset.displayName}"
                        } else {
                            task.author?.takeIf { it.isNotBlank() } ?: task.formatLabel
                        }

                        Text(
                            text = queueLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Karışık Çalma (Shuffle)
                            IconButton(
                                onClick = onToggleShuffle,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = "Karışık Çal",
                                    tint = shuffleTint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // Tekrar Modu (OFF / ALL / ONE)
                            IconButton(
                                onClick = onCycleRepeatMode,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (state.repeatMode == MiniAudioPlayerManager.REPEAT_MODE_ONE) {
                                        Icons.Rounded.RepeatOne
                                    } else {
                                        Icons.Rounded.Repeat
                                    },
                                    contentDescription = when (state.repeatMode) {
                                        MiniAudioPlayerManager.REPEAT_MODE_ONE -> "Tek Parçayı Tekrarla"
                                        MiniAudioPlayerManager.REPEAT_MODE_ALL -> "Tümünü Tekrarla"
                                        else -> "Tekrar Kapalı"
                                    },
                                    tint = repeatTint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // 5-Bant Ekolayzer
                            IconButton(
                                onClick = { showEqualizerDialog = true },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = "Ekolayzer",
                                    tint = eqTint,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            // Şarkı Sözleri (LRC)
                            IconButton(
                                onClick = { showLyricsDialog = true },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lyrics,
                                    contentDescription = "Şarkı Sözleri",
                                    tint = lyricsTint,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    Slider(
                        value = currentFraction,
                        onValueChange = { fraction ->
                            draggingFraction = fraction
                        },
                        onValueChangeFinished = {
                            val targetFraction = draggingFraction
                            draggingFraction = null
                            if (targetFraction != null && durationMs > 0L) {
                                onSeekTo((targetFraction * durationMs).toLong())
                            }
                        },
                        enabled = durationMs > 0L,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        )
                    )
                }
            }

            if (showEqualizerDialog) {
                EqualizerPresetDialog(
                    selectedPreset = state.equalizerPreset,
                    isPlaying = state.isPlaying,
                    onSelectPreset = { preset ->
                        onSelectEqualizerPreset(preset)
                        showEqualizerDialog = false
                    },
                    onDismiss = { showEqualizerDialog = false }
                )
            }

            if (showLyricsDialog) {
                LyricsViewerDialog(
                    task = task,
                    lyricsText = lyricsOverride ?: task.lyricsText,
                    positionMs = positionMs,
                    isFetchingLyrics = isFetchingLyrics,
                    onSeekTo = onSeekTo,
                    onFetchLyrics = { onFetchLyrics(task) },
                    onDismiss = { showLyricsDialog = false }
                )
            }
        }
    }
}

/**
 * 5-Bant donanım ekolayzer ön ayar seçim diyaloğu.
 */
@Composable
private fun EqualizerPresetDialog(
    selectedPreset: EqualizerPreset,
    isPlaying: Boolean,
    onSelectPreset: (EqualizerPreset) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "5-Bant Ekolayzer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Kapat",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                EqualizerPreset.entries.forEach { preset ->
                    val isSelected = preset == selectedPreset
                    val rowContainerColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        animationSpec = tween(durationMillis = 200),
                        label = "eq_row_bg"
                    )
                    val rowBorderColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        animationSpec = tween(durationMillis = 200),
                        label = "eq_row_border"
                    )
                    Surface(
                        onClick = { onSelectPreset(preset) },
                        shape = RoundedCornerShape(12.dp),
                        color = rowContainerColor,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 0.5.dp,
                            color = rowBorderColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                EqualizerMiniBars(
                                    bandLevelsMb = preset.bandLevelsMb,
                                    highlight = isSelected,
                                    isPlaying = isPlaying && isSelected
                                )
                                Text(
                                    text = preset.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Seçili",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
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
private fun EqualizerMiniBars(
    bandLevelsMb: List<Short>,
    highlight: Boolean,
    isPlaying: Boolean = false
) {
    val barColor by animateColorAsState(
        targetValue = if (highlight) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        },
        animationSpec = tween(durationMillis = 200),
        label = "eq_bar_color"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "eq_wave_transition")
    val barFactors = List(5) { index ->
        val animatedFactor by infiniteTransition.animateFloat(
            initialValue = 0.25f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 420 + (index % 3) * 110 + index * 40,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "eq_bar_wave_$index"
        )
        animatedFactor
    }

    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier.height(22.dp)
    ) {
        bandLevelsMb.take(5).forEachIndexed { index, level ->
            // -500..500 mB aralığını 6dp..22dp yüksekliğe haritala
            val normalized = ((level.toInt() + 500) / 1000f).coerceIn(0.18f, 1f)
            val targetFraction = if (isPlaying) {
                (0.24f + normalized * barFactors[index] * 0.76f).coerceIn(0.2f, 1f)
            } else {
                (normalized * 0.36f).coerceIn(0.18f, 0.42f)
            }
            val barFraction by animateFloatAsState(
                targetValue = targetFraction,
                animationSpec = tween(durationMillis = if (isPlaying) 120 else 280),
                label = "eq_bar_height_$index"
            )
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height((22f * barFraction).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(barColor)
            )
        }
    }
}

/**
 * Senkronize LRC zaman damgalı veya düz metin şarkı sözü görüntüleme penceresi.
 */
@Composable
private fun LyricsViewerDialog(
    task: DownloadTask,
    lyricsText: String?,
    positionMs: Long,
    isFetchingLyrics: Boolean,
    onSeekTo: (Long) -> Unit,
    onFetchLyrics: () -> Unit,
    onDismiss: () -> Unit
) {
    val lrcLines = remember(lyricsText) {
        if (lyricsText.isNullOrBlank()) {
            emptyList()
        } else {
            runCatching { LrcLyricsFetcher.parseLrcTimestamps(lyricsText) }
                .getOrDefault(emptyList())
        }
    }

    val activeLineIndex = remember(lrcLines, positionMs) {
        if (lrcLines.isEmpty()) {
            -1
        } else {
            lrcLines.indexOfLast { it.timeMs <= positionMs }
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(activeLineIndex) {
        if (activeLineIndex >= 0 && lrcLines.isNotEmpty()) {
            val targetScrollIndex = (activeLineIndex - 2).coerceAtLeast(0)
            listState.animateScrollToItem(targetScrollIndex)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 260.dp, max = 520.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Başlık satırı
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lyrics,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Şarkı Sözleri",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onFetchLyrics,
                        enabled = !isFetchingLyrics,
                        modifier = Modifier.size(36.dp)
                    ) {
                        if (isFetchingLyrics) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Söz Ara / Yenile",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Kapat",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 380.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isFetchingLyrics && lyricsText.isNullOrBlank() -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.primary,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = "Şarkı sözleri aranıyor...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        lrcLines.isNotEmpty() -> {
                            LazyColumn(
                                state = listState,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                itemsIndexed(lrcLines) { index, line ->
                                    val isActive = index == activeLineIndex
                                    val lineTextColor by animateColorAsState(
                                        targetValue = if (isActive) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                                        },
                                        animationSpec = tween(durationMillis = 220),
                                        label = "lrc_line_text_color"
                                    )
                                    val lineBgColor by animateColorAsState(
                                        targetValue = if (isActive) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            Color.Transparent
                                        },
                                        animationSpec = tween(durationMillis = 220),
                                        label = "lrc_line_bg_color"
                                    )
                                    Text(
                                        text = line.text,
                                        style = if (isActive) {
                                            MaterialTheme.typography.titleMedium
                                        } else {
                                            MaterialTheme.typography.bodyMedium
                                        },
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                        color = lineTextColor,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(lineBgColor)
                                            .clickable { onSeekTo(line.timeMs) }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        !lyricsText.isNullOrBlank() -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = lyricsText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        else -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    text = "Bu parça için kayıtlı şarkı sözü bulunamadı.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = onFetchLyrics,
                                    enabled = !isFetchingLyrics,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Text("Söz Ara")
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Kapat")
                    }
                }
            }
        }
    }
}
