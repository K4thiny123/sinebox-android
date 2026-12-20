package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Movie
import com.example.data.model.WatchProgress
import com.example.data.model.WatchlistItem
import com.example.data.model.formatPlaybackTime
import com.example.ui.components.SourceBadge
import com.example.ui.state.UiState
import com.example.ui.theme.SineCharcoal
import com.example.ui.theme.SineCrimson
import com.example.ui.theme.SineElevated
import com.example.ui.theme.SineObsidian

@Composable
fun MyListScreen(
    watchlistState: UiState<List<WatchlistItem>>,
    historyState: UiState<List<WatchProgress>>,
    bottomPadding: PaddingValues,
    onMovieClick: (Movie) -> Unit,
    onPlayMovie: (Movie) -> Unit,
    onResumeHistory: (WatchProgress) -> Unit,
    onRemoveWatchlist: (Movie) -> Unit,
    onRemoveHistory: (String) -> Unit
) {
    var activeTab by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SineObsidian)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Text(
            text = "MY LIBRARY",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        PrimaryTabRow(
            selectedTabIndex = activeTab,
            containerColor = SineObsidian,
            contentColor = Color.White
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("My List", style = MaterialTheme.typography.labelLarge) },
                modifier = Modifier.testTag("tab_my_list")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Continue Watching", style = MaterialTheme.typography.labelLarge) },
                modifier = Modifier.testTag("tab_history")
            )
        }

        if (activeTab == 0) {
            when (watchlistState) {
                is UiState.Loading -> LoadingCentered()
                is UiState.Error -> ErrorCentered(watchlistState.message)
                is UiState.Success -> {
                    val items = watchlistState.data
                    if (items.isEmpty()) {
                        EmptyLibraryState(
                            icon = Icons.Rounded.BookmarkBorder,
                            title = stringResource(R.string.empty_my_list_title),
                            body = stringResource(R.string.empty_my_list_body)
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 14.dp,
                                bottom = bottomPadding.calculateBottomPadding() + 24.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(items, key = { it.movieId }) { item ->
                                val movie = item.toMovie()
                                SavedMovieRow(
                                    title = item.title,
                                    subtitle = "${item.year} · ${item.category}",
                                    imageUrl = item.backdropUrl.ifBlank { item.posterUrl },
                                    sourceLabel = item.sourceLabel,
                                    progressFraction = null,
                                    onClick = { onMovieClick(movie) },
                                    onPlay = { onPlayMovie(movie) },
                                    onDelete = { onRemoveWatchlist(movie) }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            when (historyState) {
                is UiState.Loading -> LoadingCentered()
                is UiState.Error -> ErrorCentered(historyState.message)
                is UiState.Success -> {
                    val items = historyState.data
                    if (items.isEmpty()) {
                        EmptyLibraryState(
                            icon = Icons.Rounded.History,
                            title = stringResource(R.string.empty_history_title),
                            body = stringResource(R.string.empty_history_body)
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 14.dp,
                                bottom = bottomPadding.calculateBottomPadding() + 24.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(items, key = { it.movieId }) { entry ->
                                val movie = entry.toMovie()
                                val subtitle = if (entry.durationMs > 0L) {
                                    "${formatPlaybackTime(entry.positionMs)} / ${formatPlaybackTime(entry.durationMs)}"
                                } else {
                                    "${entry.year} · ${entry.category}"
                                }
                                SavedMovieRow(
                                    title = entry.title,
                                    subtitle = subtitle,
                                    imageUrl = entry.backdropUrl.ifBlank { entry.posterUrl },
                                    sourceLabel = entry.sourceLabel,
                                    progressFraction = entry.progressFraction,
                                    onClick = { onMovieClick(movie) },
                                    onPlay = { onResumeHistory(entry) },
                                    onDelete = { onRemoveHistory(entry.movieId) }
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
private fun SavedMovieRow(
    title: String,
    subtitle: String,
    imageUrl: String,
    sourceLabel: String,
    progressFraction: Float?,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SineCharcoal)
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(114.dp)
                .height(68.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SineElevated)
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.img_hero_fallback_1797776147919),
                error = painterResource(R.drawable.img_hero_fallback_1797776147919),
                modifier = Modifier.fillMaxSize()
            )
            if (progressFraction != null && progressFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .align(Alignment.BottomStart)
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction.coerceAtLeast(0.05f))
                            .height(3.5.dp)
                            .background(SineCrimson)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            SourceBadge(label = sourceLabel)
        }
        IconButton(onClick = onPlay) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "Play $title",
                tint = Color.White
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Remove $title",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyLibraryState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LoadingCentered() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = SineCrimson)
    }
}

@Composable
private fun ErrorCentered(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
