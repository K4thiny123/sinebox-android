package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.signOutUser
import com.example.data.repository.MovieRepository
import com.example.data.repository.UserLibraryRepository
import com.example.ui.components.MovieDetailSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyListScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.state.MainViewModel
import com.example.ui.state.UiState
import com.example.ui.theme.SineBoxTheme
import com.example.ui.theme.SineCharcoal
import com.example.ui.theme.SineCrimson
import com.example.ui.theme.SineObsidian
import com.example.ui.theme.SineTextSecondary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SineBoxTheme {
                AppContent()
            }
        }
    }
}

private enum class AppTab(
    val route: String,
    val labelRes: Int,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    HOME("home", R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    SEARCH("search", R.string.nav_search, Icons.Rounded.Search, Icons.Outlined.Search),
    MY_LIST("my_list", R.string.nav_my_list, Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder),
    PROFILE("profile", R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.PersonOutline)
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedSineBoxApp(user = user)
        }
    }
}

@Composable
private fun AuthenticatedSineBoxApp(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: MainViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    movieRepository = MovieRepository(),
                    libraryRepository = UserLibraryRepository(db),
                    currentUserId = user.uid,
                    displayName = user.displayName ?: "SineBox Viewer"
                )
            }
        }
    )

    val heroMovies by viewModel.heroMovies.collectAsStateWithLifecycle()
    val shelves by viewModel.shelves.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshingCatalog.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
    val detailSheet by viewModel.detailSheet.collectAsStateWithLifecycle()
    val activePlayback by viewModel.activePlayback.collectAsStateWithLifecycle()
    val watchlistState by viewModel.watchlistState.collectAsStateWithLifecycle()
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val watchlistItems = (watchlistState as? UiState.Success)?.data.orEmpty()
    val historyItems = (historyState as? UiState.Success)?.data.orEmpty()
    val watchlistIds = remember(watchlistItems) { watchlistItems.map { it.movieId }.toSet() }
    val allMovies = remember(heroMovies, shelves) { viewModel.allLoadedMovies() }

    var currentTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        val message = statusBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.dismissStatusBanner()
    }

    if (currentTab != AppTab.HOME && activePlayback == null) {
        BackHandler { currentTab = AppTab.HOME }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 600.dp

        Scaffold(
            containerColor = SineObsidian,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = SineCharcoal,
                        contentColor = Color.White
                    )
                }
            },
            bottomBar = {
                if (!isExpanded && activePlayback == null) {
                    NavigationBar(
                        containerColor = SineCharcoal.copy(alpha = 0.96f),
                        contentColor = Color.White
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = Color.White,
                                    indicatorColor = SineCrimson,
                                    unselectedIconColor = SineTextSecondary,
                                    unselectedTextColor = SineTextSecondary
                                ),
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize()) {
                if (isExpanded && activePlayback == null) {
                    NavigationRail(
                        containerColor = SineCharcoal,
                        contentColor = Color.White
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = Color.White,
                                    indicatorColor = SineCrimson,
                                    unselectedIconColor = SineTextSecondary,
                                    unselectedTextColor = SineTextSecondary
                                ),
                                modifier = Modifier.testTag("rail_${tab.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    val contentPadding = if (isExpanded) PaddingValues(0.dp) else innerPadding
                    when (currentTab) {
                        AppTab.HOME -> HomeScreen(
                            heroMovies = heroMovies,
                            shelves = shelves,
                            continueWatching = historyItems,
                            watchlistIds = watchlistIds,
                            selectedCategory = selectedCategory,
                            isRefreshing = isRefreshing,
                            bottomPadding = contentPadding,
                            onSelectCategory = viewModel::selectCategory,
                            onRefresh = viewModel::refreshLiveCatalog,
                            onSearchClick = { currentTab = AppTab.SEARCH },
                            onMovieClick = viewModel::openMovieDetails,
                            onPlayMovie = { movie -> viewModel.playMovie(movie) },
                            onToggleWatchlist = viewModel::toggleWatchlist,
                            onResumeHistory = { entry ->
                                viewModel.playMovie(
                                    movie = entry.toMovie(),
                                    resumePositionMs = entry.positionMs
                                )
                            }
                        )

                        AppTab.SEARCH -> SearchScreen(
                            query = searchQuery,
                            results = searchResults,
                            recommendedMovies = allMovies.take(20),
                            isSearching = isSearching,
                            bottomPadding = contentPadding,
                            onQueryChange = viewModel::onSearchQueryChanged,
                            onMovieClick = viewModel::openMovieDetails,
                            onPlayMovie = { movie -> viewModel.playMovie(movie) }
                        )

                        AppTab.MY_LIST -> MyListScreen(
                            watchlistState = watchlistState,
                            historyState = historyState,
                            bottomPadding = contentPadding,
                            onMovieClick = viewModel::openMovieDetails,
                            onPlayMovie = { movie -> viewModel.playMovie(movie) },
                            onResumeHistory = { entry ->
                                viewModel.playMovie(
                                    movie = entry.toMovie(),
                                    resumePositionMs = entry.positionMs
                                )
                            },
                            onRemoveWatchlist = { movie ->
                                viewModel.toggleWatchlist(movie, isCurrentlySaved = true)
                            },
                            onRemoveHistory = viewModel::removeHistoryItem
                        )

                        AppTab.PROFILE -> ProfileScreen(
                            displayName = user.displayName ?: "SineBox Viewer",
                            email = user.email,
                            photoUrl = user.photoUrl?.toString(),
                            savedCount = watchlistItems.size,
                            watchedCount = historyItems.size,
                            catalogCount = allMovies.size,
                            bottomPadding = contentPadding,
                            onSignOutClick = {
                                viewModel.clearTransientStateForSignOut()
                                signOutUser(credentialManager, scope)
                            }
                        )
                    }
                }
            }
        }

        detailSheet?.let { sheet ->
            val movie = sheet.movie
            val isSaved = movie.sanitizedId in watchlistIds
            val savedProgress = historyItems.firstOrNull { it.movieId == movie.sanitizedId }
            val resumeMs = if (savedProgress != null && savedProgress.durationMs > 0L &&
                savedProgress.positionMs < savedProgress.durationMs - 10_000L
            ) {
                savedProgress.positionMs
            } else {
                0L
            }
            val similar = remember(movie.sanitizedId, allMovies) {
                allMovies.filter {
                    it.sanitizedId != movie.sanitizedId && it.category == movie.category
                }.take(10)
            }
            MovieDetailSheet(
                state = sheet,
                isInWatchlist = isSaved,
                resumePositionMs = resumeMs,
                similarMovies = similar,
                onDismiss = viewModel::closeMovieDetails,
                onPlayClick = {
                    viewModel.playMovie(
                        movie = movie,
                        preferredSourceIndex = sheet.selectedSourceIndex,
                        preResolvedSources = sheet.resolvedSources,
                        resumePositionMs = resumeMs
                    )
                },
                onToggleWatchlist = { viewModel.toggleWatchlist(movie, isSaved) },
                onSelectSource = viewModel::selectDetailSource,
                onSelectSimilar = viewModel::openMovieDetails
            )
        }

        AnimatedVisibility(
            visible = activePlayback != null,
            enter = slideInVertically { it },
            exit = slideOutVertically { it }
        ) {
            activePlayback?.let { playback ->
                VideoPlayerScreen(
                    playback = playback,
                    onSwitchSource = viewModel::switchPlaybackSource,
                    onRetryAlternate = viewModel::retryPlaybackSource,
                    onSaveProgress = { url, pos, dur ->
                        viewModel.saveProgress(playback.movie, url, pos, dur)
                    },
                    onClose = viewModel::closePlayer
                )
            }
        }
    }
}
