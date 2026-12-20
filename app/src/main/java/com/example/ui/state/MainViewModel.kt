package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Movie
import com.example.data.model.MovieCategories
import com.example.data.model.MovieShelf
import com.example.data.model.StreamSource
import com.example.data.model.WatchProgress
import com.example.data.model.WatchlistItem
import com.example.data.repository.MovieRepository
import com.example.data.repository.UserLibraryRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ActivePlayback(
    val movie: Movie,
    val sources: List<StreamSource>,
    val activeSourceIndex: Int = 0,
    val startPositionMs: Long = 0L,
    val isResolving: Boolean = false,
    val errorMessage: String? = null
) {
    val activeSource: StreamSource?
        get() = sources.getOrNull(activeSourceIndex)
}

data class DetailSheetState(
    val movie: Movie,
    val resolvedSources: List<StreamSource> = movie.directSources,
    val isLoadingSources: Boolean = false,
    val selectedSourceIndex: Int = 0
)

class MainViewModel(
    private val movieRepository: MovieRepository,
    private val libraryRepository: UserLibraryRepository,
    private val currentUserId: String,
    displayName: String
) : ViewModel() {

    private val _heroMovies = MutableStateFlow(movieRepository.getHeroMovies())
    val heroMovies: StateFlow<List<Movie>> = _heroMovies.asStateFlow()

    private val _shelves = MutableStateFlow(movieRepository.getInitialShelves())
    val shelves: StateFlow<List<MovieShelf>> = _shelves.asStateFlow()

    private val _isRefreshingCatalog = MutableStateFlow(false)
    val isRefreshingCatalog: StateFlow<Boolean> = _isRefreshingCatalog.asStateFlow()

    private val _selectedCategory = MutableStateFlow(MovieCategories.ALL)
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Movie>>(emptyList())
    val searchResults: StateFlow<List<Movie>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _detailSheet = MutableStateFlow<DetailSheetState?>(null)
    val detailSheet: StateFlow<DetailSheetState?> = _detailSheet.asStateFlow()

    private val _activePlayback = MutableStateFlow<ActivePlayback?>(null)
    val activePlayback: StateFlow<ActivePlayback?> = _activePlayback.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private var searchJob: Job? = null
    private var resolveJob: Job? = null

    val watchlistState: StateFlow<UiState<List<WatchlistItem>>> =
        libraryRepository.observeWatchlist(currentUserId)
            .map<List<WatchlistItem>, UiState<List<WatchlistItem>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val rootError = fsError ?: error
                Log.w(TAG, "Error observing watchlist", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load My List"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val historyState: StateFlow<UiState<List<WatchProgress>>> =
        libraryRepository.observeHistory(currentUserId)
            .map<List<WatchProgress>, UiState<List<WatchProgress>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val rootError = fsError ?: error
                Log.w(TAG, "Error observing watch history", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load history"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    init {
        viewModelScope.launch {
            libraryRepository.ensureUserProfile(currentUserId, displayName)
        }
        refreshLiveCatalog()
    }

    fun refreshLiveCatalog() {
        if (_isRefreshingCatalog.value) return
        viewModelScope.launch {
            _isRefreshingCatalog.value = true
            try {
                val live = movieRepository.fetchLiveShelves()
                if (live.isNotEmpty()) {
                    _shelves.value = live
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Live catalog refresh failed: ${e.message}")
            } finally {
                _isRefreshingCatalog.value = false
            }
        }
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
        viewModelScope.launch {
            libraryRepository.updatePreferredCategory(currentUserId, category)
        }
    }

    fun allLoadedMovies(): List<Movie> {
        val out = mutableListOf<Movie>()
        val seen = mutableSetOf<String>()
        for (movie in _heroMovies.value + _shelves.value.flatMap { it.movies }) {
            if (seen.add(movie.sanitizedId.lowercase())) out.add(movie)
        }
        return out
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }
        searchJob = viewModelScope.launch {
            _isSearching.value = true
            delay(320L)
            try {
                _searchResults.value = movieRepository.searchMovies(trimmed, allLoadedMovies())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Search failed: ${e.message}")
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun openMovieDetails(movie: Movie) {
        _detailSheet.value = DetailSheetState(
            movie = movie,
            resolvedSources = movie.directSources,
            isLoadingSources = true
        )
        viewModelScope.launch {
            val sources = try {
                movieRepository.resolvePlayableSources(movie)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                movie.directSources
            }
            val current = _detailSheet.value
            if (current?.movie?.sanitizedId == movie.sanitizedId) {
                _detailSheet.value = current.copy(
                    resolvedSources = sources,
                    isLoadingSources = false,
                    selectedSourceIndex = 0
                )
            }
        }
    }

    fun selectDetailSource(index: Int) {
        val current = _detailSheet.value ?: return
        if (index in current.resolvedSources.indices) {
            _detailSheet.value = current.copy(selectedSourceIndex = index)
        }
    }

    fun closeMovieDetails() {
        _detailSheet.value = null
    }

    fun toggleWatchlist(movie: Movie, isCurrentlySaved: Boolean) {
        viewModelScope.launch {
            val result = if (isCurrentlySaved) {
                libraryRepository.removeFromWatchlist(currentUserId, movie.sanitizedId)
            } else {
                val streamUrl = _detailSheet.value
                    ?.takeIf { it.movie.sanitizedId == movie.sanitizedId }
                    ?.resolvedSources?.firstOrNull()?.url
                libraryRepository.addToWatchlist(currentUserId, movie, streamUrl)
            }
            result.onFailure {
                _statusBanner.value = "Could not update My List. Please check your connection."
            }.onSuccess {
                _statusBanner.value = if (isCurrentlySaved) {
                    "Removed \"${movie.title}\" from My List"
                } else {
                    "Added \"${movie.title}\" to My List"
                }
            }
        }
    }

    fun removeHistoryItem(movieId: String) {
        viewModelScope.launch {
            libraryRepository.removeFromHistory(currentUserId, movieId)
        }
    }

    fun playMovie(
        movie: Movie,
        preferredSourceIndex: Int = 0,
        preResolvedSources: List<StreamSource>? = null,
        resumePositionMs: Long? = null
    ) {
        _detailSheet.value = null
        resolveJob?.cancel()

        val savedResume = resumePositionMs ?: run {
            val historyList = (historyState.value as? UiState.Success)?.data.orEmpty()
            val entry = historyList.firstOrNull { it.movieId == movie.sanitizedId }
            if (entry != null && entry.durationMs > 0L && entry.positionMs < entry.durationMs - 10_000L) {
                entry.positionMs
            } else {
                0L
            }
        }

        val initialSources = preResolvedSources?.takeIf { it.isNotEmpty() } ?: movie.directSources
        if (initialSources.isNotEmpty()) {
            val safeIndex = preferredSourceIndex.coerceIn(0, initialSources.lastIndex)
            _activePlayback.value = ActivePlayback(
                movie = movie,
                sources = initialSources,
                activeSourceIndex = safeIndex,
                startPositionMs = savedResume,
                isResolving = false
            )
            // Enrich alternate sources in background if Archive identifier exists
            if (!movie.archiveIdentifier.isNullOrBlank()) {
                resolveJob = viewModelScope.launch {
                    val all = movieRepository.resolvePlayableSources(movie)
                    val active = _activePlayback.value
                    if (active?.movie?.sanitizedId == movie.sanitizedId && all.size > active.sources.size) {
                        _activePlayback.value = active.copy(sources = all)
                    }
                }
            }
        } else {
            _activePlayback.value = ActivePlayback(
                movie = movie,
                sources = emptyList(),
                startPositionMs = savedResume,
                isResolving = true
            )
            resolveJob = viewModelScope.launch {
                val resolved = try {
                    movieRepository.resolvePlayableSources(movie)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    emptyList()
                }
                val active = _activePlayback.value ?: return@launch
                if (active.movie.sanitizedId != movie.sanitizedId) return@launch
                if (resolved.isNotEmpty()) {
                    _activePlayback.value = active.copy(
                        sources = resolved,
                        activeSourceIndex = 0,
                        isResolving = false,
                        errorMessage = null
                    )
                } else {
                    _activePlayback.value = active.copy(
                        isResolving = false,
                        errorMessage = "No playable MP4 stream found for this title on Archive.org."
                    )
                }
            }
        }
    }

    fun switchPlaybackSource(index: Int, currentPositionMs: Long) {
        val current = _activePlayback.value ?: return
        if (index !in current.sources.indices) return
        _activePlayback.value = current.copy(
            activeSourceIndex = index,
            startPositionMs = currentPositionMs.coerceAtLeast(0L),
            errorMessage = null
        )
    }

    fun retryPlaybackSource(currentPositionMs: Long) {
        val current = _activePlayback.value ?: return
        if (current.sources.size > 1) {
            val nextIdx = (current.activeSourceIndex + 1) % current.sources.size
            switchPlaybackSource(nextIdx, currentPositionMs)
        } else {
            playMovie(current.movie, resumePositionMs = currentPositionMs)
        }
    }

    fun saveProgress(movie: Movie, streamUrl: String, positionMs: Long, durationMs: Long) {
        if (positionMs < 2_000L && durationMs <= 0L) return
        viewModelScope.launch {
            libraryRepository.saveWatchProgress(
                userId = currentUserId,
                movie = movie,
                streamUrl = streamUrl,
                positionMs = positionMs,
                durationMs = durationMs
            )
        }
    }

    fun closePlayer() {
        resolveJob?.cancel()
        _activePlayback.value = null
    }

    fun dismissStatusBanner() {
        _statusBanner.value = null
    }

    fun clearTransientStateForSignOut() {
        resolveJob?.cancel()
        searchJob?.cancel()
        _activePlayback.value = null
        _detailSheet.value = null
    }

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
