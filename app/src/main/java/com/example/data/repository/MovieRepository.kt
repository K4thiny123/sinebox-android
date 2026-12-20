package com.example.data.repository

import com.example.data.catalog.CuratedCatalog
import com.example.data.model.Movie
import com.example.data.model.MovieCategories
import com.example.data.model.MovieShelf
import com.example.data.model.StreamSource
import com.example.data.network.ArchiveApiClient
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.util.concurrent.ConcurrentHashMap

class MovieRepository(
    private val archiveApi: ArchiveApiClient = ArchiveApiClient()
) {
    private val streamCache = ConcurrentHashMap<String, List<StreamSource>>()

    fun getInitialShelves(): List<MovieShelf> {
        val curated = CuratedCatalog.allCuratedMovies
        return listOfNotNull(
            MovieShelf(
                id = "trending_open",
                title = "Trending Open Cinema",
                subtitle = "Instant HD streams",
                movies = curated.filter { it.isNew }
            ).takeIf { it.movies.isNotEmpty() },
            MovieShelf(
                id = "scifi_curated",
                title = "Sci-Fi & Future Worlds",
                movies = curated.filter { it.category == MovieCategories.SCI_FI }
            ).takeIf { it.movies.isNotEmpty() },
            MovieShelf(
                id = "horror_curated",
                title = "Horror & Late Night Thrillers",
                movies = curated.filter { it.category == MovieCategories.HORROR }
            ).takeIf { it.movies.isNotEmpty() },
            MovieShelf(
                id = "noir_curated",
                title = "Film Noir & Mystery",
                movies = curated.filter { it.category == MovieCategories.NOIR }
            ).takeIf { it.movies.isNotEmpty() },
            MovieShelf(
                id = "animation_curated",
                title = "Animation & Family",
                movies = curated.filter { it.category == MovieCategories.ANIMATION }
            ).takeIf { it.movies.isNotEmpty() },
            MovieShelf(
                id = "comedy_western_curated",
                title = "Comedy, Action & Westerns",
                movies = curated.filter {
                    it.category == MovieCategories.COMEDY || it.category == MovieCategories.WESTERN
                }
            ).takeIf { it.movies.isNotEmpty() }
        )
    }

    fun getHeroMovies(): List<Movie> = CuratedCatalog.featuredHeroMovies

    suspend fun fetchLiveShelves(): List<MovieShelf> = coroutineScope {
        val latestDeferred = async {
            archiveApi.fetchCollectionMovies(
                query = "(collection:feature_films OR collection:opensource_movies)",
                category = MovieCategories.NEW_OPEN,
                sortBy = "addeddate desc",
                rows = 16
            )
        }
        val sciFiDeferred = async {
            archiveApi.fetchCollectionMovies(
                query = "collection:SciFi_Horror AND (subject:sci-fi OR subject:\"science fiction\" OR title:space OR title:mars)",
                category = MovieCategories.SCI_FI,
                sortBy = "downloads desc",
                rows = 16
            )
        }
        val horrorDeferred = async {
            archiveApi.fetchCollectionMovies(
                query = "collection:SciFi_Horror",
                category = MovieCategories.HORROR,
                sortBy = "downloads desc",
                rows = 16
            )
        }
        val comedyDeferred = async {
            archiveApi.fetchCollectionMovies(
                query = "collection:Comedy_Films",
                category = MovieCategories.COMEDY,
                sortBy = "downloads desc",
                rows = 16
            )
        }
        val noirDeferred = async {
            archiveApi.fetchCollectionMovies(
                query = "collection:Film_Noir",
                category = MovieCategories.NOIR,
                sortBy = "downloads desc",
                rows = 16
            )
        }
        val animationDeferred = async {
            archiveApi.fetchCollectionMovies(
                query = "collection:animationandcartoons",
                category = MovieCategories.ANIMATION,
                sortBy = "downloads desc",
                rows = 16
            )
        }
        val classicsDeferred = async {
            archiveApi.fetchCollectionMovies(
                query = "collection:feature_films",
                category = MovieCategories.CLASSICS,
                sortBy = "downloads desc",
                rows = 18
            )
        }

        val curated = CuratedCatalog.allCuratedMovies
        val latestLive = latestDeferred.await()
        val sciFiLive = sciFiDeferred.await()
        val horrorLive = horrorDeferred.await()
        val comedyLive = comedyDeferred.await()
        val noirLive = noirDeferred.await()
        val animationLive = animationDeferred.await()
        val classicsLive = classicsDeferred.await()

        listOf(
            MovieShelf(
                id = "trending_open",
                title = "Trending Open Cinema",
                subtitle = "Blender Foundation & HD Samples",
                movies = mergeDistinct(curated.filter { it.isNew }, latestLive.take(6))
            ),
            MovieShelf(
                id = "latest_uploads",
                title = "Newly Added on Archive",
                subtitle = "Fresh public-domain uploads",
                movies = latestLive
            ),
            MovieShelf(
                id = "scifi_row",
                title = "Sci-Fi & Space Adventures",
                movies = mergeDistinct(curated.filter { it.category == MovieCategories.SCI_FI }, sciFiLive)
            ),
            MovieShelf(
                id = "horror_row",
                title = "Horror & Late Night Thrillers",
                movies = mergeDistinct(curated.filter { it.category == MovieCategories.HORROR }, horrorLive)
            ),
            MovieShelf(
                id = "noir_row",
                title = "Film Noir & Mystery",
                movies = mergeDistinct(curated.filter { it.category == MovieCategories.NOIR }, noirLive)
            ),
            MovieShelf(
                id = "animation_row",
                title = "Animation & Shorts",
                movies = mergeDistinct(curated.filter { it.category == MovieCategories.ANIMATION }, animationLive)
            ),
            MovieShelf(
                id = "comedy_row",
                title = "Comedy & Feel-Good Classics",
                movies = mergeDistinct(curated.filter { it.category == MovieCategories.COMEDY }, comedyLive)
            ),
            MovieShelf(
                id = "classics_row",
                title = "All-Time Public Domain Features",
                movies = mergeDistinct(
                    curated.filter { it.category == MovieCategories.WESTERN },
                    classicsLive
                )
            )
        ).filter { it.movies.isNotEmpty() }
    }

    suspend fun searchMovies(query: String, localPool: List<Movie>): List<Movie> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return emptyList()

        val localMatches = localPool.filter { movie ->
            movie.title.contains(trimmed, ignoreCase = true) ||
                movie.subtitle.contains(trimmed, ignoreCase = true) ||
                movie.category.contains(trimmed, ignoreCase = true) ||
                movie.genres.any { it.contains(trimmed, ignoreCase = true) } ||
                movie.sourceLabel.contains(trimmed, ignoreCase = true)
        }
        val remoteMatches = archiveApi.searchMovies(trimmed, rows = 30)
        return mergeDistinct(localMatches, remoteMatches)
    }

    suspend fun resolvePlayableSources(movie: Movie): List<StreamSource> {
        streamCache[movie.sanitizedId]?.takeIf { it.isNotEmpty() }?.let { return it }

        val combined = mutableListOf<StreamSource>()
        // Prioritize verified direct sources first for instant playback
        combined.addAll(movie.directSources)

        // Also enrich from Archive.org metadata for alternate qualities/mirrors
        val archiveId = movie.archiveIdentifier
        if (!archiveId.isNullOrBlank()) {
            val resolved = archiveApi.resolveStreamSources(archiveId)
            combined.addAll(resolved)
        }

        val distinct = combined.distinctBy { it.url }
        if (distinct.isNotEmpty()) {
            streamCache[movie.sanitizedId] = distinct
        }
        return distinct
    }

    private fun mergeDistinct(primary: List<Movie>, secondary: List<Movie>): List<Movie> {
        val seen = mutableSetOf<String>()
        val out = mutableListOf<Movie>()
        for (movie in primary + secondary) {
            val key = movie.sanitizedId.lowercase()
            if (seen.add(key)) out.add(movie)
        }
        return out
    }
}
