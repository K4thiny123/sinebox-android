package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Movie
import com.example.data.model.MovieCategories
import com.example.data.model.MovieShelf
import com.example.data.model.WatchProgress
import com.example.ui.components.ContinueWatchingCard
import com.example.ui.components.GenreMetaRow
import com.example.ui.components.MoviePosterCard
import com.example.ui.components.SineBoxWordmark
import com.example.ui.theme.SineCrimson
import com.example.ui.theme.SineGold
import com.example.ui.theme.SineObsidian

@Composable
fun HomeScreen(
    heroMovies: List<Movie>,
    shelves: List<MovieShelf>,
    continueWatching: List<WatchProgress>,
    watchlistIds: Set<String>,
    selectedCategory: String,
    isRefreshing: Boolean,
    bottomPadding: PaddingValues,
    onSelectCategory: (String) -> Unit,
    onRefresh: () -> Unit,
    onSearchClick: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    onPlayMovie: (Movie) -> Unit,
    onToggleWatchlist: (Movie, Boolean) -> Unit,
    onResumeHistory: (WatchProgress) -> Unit
) {
    val filteredShelves = if (selectedCategory == MovieCategories.ALL) {
        shelves
    } else {
        shelves.mapNotNull { shelf ->
            val filtered = shelf.movies.filter { movie ->
                when (selectedCategory) {
                    MovieCategories.NEW_OPEN -> movie.isNew || movie.category == MovieCategories.NEW_OPEN
                    else -> movie.category == selectedCategory || movie.genres.any {
                        it.contains(selectedCategory.split(" ").first(), ignoreCase = true)
                    }
                }
            }
            if (filtered.isNotEmpty()) shelf.copy(movies = filtered) else null
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SineObsidian),
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding() + 24.dp)
    ) {
        item(key = "hero_section") {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (heroMovies.isNotEmpty()) {
                    val pagerState = rememberPagerState(pageCount = { heroMovies.size })
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(500.dp)
                    ) { page ->
                        val movie = heroMovies[page]
                        val isSaved = movie.sanitizedId in watchlistIds
                        HeroBannerItem(
                            movie = movie,
                            isInWatchlist = isSaved,
                            onPlay = { onPlayMovie(movie) },
                            onToggleWatchlist = { onToggleWatchlist(movie, isSaved) },
                            onInfo = { onMovieClick(movie) }
                        )
                    }

                    // Pager dots
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        repeat(heroMovies.size) { idx ->
                            val active = pagerState.currentPage == idx
                            Box(
                                modifier = Modifier
                                    .size(width = if (active) 20.dp else 6.dp, height = 6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (active) SineCrimson else Color.White.copy(alpha = 0.4f))
                            )
                        }
                    }
                }

                // Floating top header with wordmark, refresh, search, and genre chips
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.85f),
                                    Color.Black.copy(alpha = 0.45f),
                                    Color.Transparent
                                )
                            )
                        )
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 6.dp, top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SineBoxWordmark()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isRefreshing) {
                                Box(
                                    modifier = Modifier.size(48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = SineGold,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = onRefresh,
                                    modifier = Modifier.testTag("home_refresh_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Refresh live catalog",
                                        tint = Color.White
                                    )
                                }
                            }
                            IconButton(
                                onClick = onSearchClick,
                                modifier = Modifier.testTag("home_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Search movies",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(MovieCategories.chips) { category ->
                            val selected = category == selectedCategory
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(category) },
                                label = {
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color.White,
                                    selectedLabelColor = Color(0xFF0A0A0D),
                                    containerColor = Color.Black.copy(alpha = 0.5f),
                                    labelColor = Color.White
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = Color.White.copy(alpha = 0.25f),
                                    selectedBorderColor = Color.White
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("category_chip_${category.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }
            }
        }

        if (continueWatching.isNotEmpty() && selectedCategory == MovieCategories.ALL) {
            item(key = "continue_watching_row") {
                Column(modifier = Modifier.padding(top = 18.dp)) {
                    SectionHeader(
                        title = "Continue Watching",
                        subtitle = "${continueWatching.size} saved"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(continueWatching, key = { it.movieId }) { entry ->
                            ContinueWatchingCard(
                                progress = entry,
                                onPlayClick = { onResumeHistory(entry) }
                            )
                        }
                    }
                }
            }
        }

        items(filteredShelves, key = { it.id }) { shelf ->
            Column(modifier = Modifier.padding(top = 22.dp)) {
                SectionHeader(title = shelf.title, subtitle = shelf.subtitle)
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(shelf.movies, key = { "${shelf.id}_${it.sanitizedId}" }) { movie ->
                        MoviePosterCard(
                            movie = movie,
                            onClick = { onMovieClick(movie) }
                        )
                    }
                }
            }
        }

        if (filteredShelves.isEmpty()) {
            item(key = "empty_category") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No movies loaded yet for $selectedCategory",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(onClick = onRefresh) {
                        Text(text = stringResource(R.string.action_retry))
                    }
                }
            }
        }

        item(key = "legal_footer") {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 28.dp)
                    .border(
                        0.5.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.sources_note_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = SineGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.sources_note_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBannerItem(
    movie: Movie,
    isInWatchlist: Boolean,
    onPlay: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onInfo: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onInfo)
    ) {
        AsyncImage(
            model = movie.backdropUrl.ifBlank { movie.posterUrl },
            contentDescription = movie.title,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.img_hero_fallback_1797776147919),
            error = painterResource(R.drawable.img_hero_fallback_1797776147919),
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Black.copy(alpha = 0.45f),
                            0.4f to Color.Transparent,
                            0.72f to SineObsidian.copy(alpha = 0.85f),
                            1.0f to SineObsidian
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = movie.title,
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            GenreMetaRow(
                year = movie.year,
                durationLabel = movie.durationLabel,
                ratingLabel = movie.ratingLabel,
                sourceLabel = movie.sourceLabel
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onToggleWatchlist,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hero_watchlist_button")
                ) {
                    Icon(
                        imageVector = if (isInWatchlist) Icons.Rounded.Check else Icons.Rounded.Add,
                        contentDescription = null,
                        tint = if (isInWatchlist) SineCrimson else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isInWatchlist) stringResource(R.string.action_in_list) else stringResource(R.string.action_my_list),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }

                Button(
                    onClick = onPlay,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0A0A0D)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hero_play_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_play),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = CircleShape,
                    modifier = Modifier.border(0.5.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                ) {
                    IconButton(
                        onClick = onInfo,
                        modifier = Modifier.testTag("hero_info_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = stringResource(R.string.action_info),
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String = "") {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
