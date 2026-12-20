package com.example.data.model

data class StreamSource(
    val label: String,
    val url: String,
    val quality: String = "HD",
    val format: String = "MP4",
    val sizeMb: Long? = null
)

data class Movie(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val posterUrl: String,
    val backdropUrl: String,
    val category: String,
    val genres: List<String>,
    val year: Int,
    val durationLabel: String,
    val ratingLabel: String = "PG-13",
    val sourceLabel: String,
    val archiveIdentifier: String? = null,
    val directSources: List<StreamSource> = emptyList(),
    val isFeatured: Boolean = false,
    val isNew: Boolean = false
) {
    val sanitizedId: String
        get() = sanitizeMovieId(id)
}

data class MovieShelf(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val movies: List<Movie>
)

fun sanitizeMovieId(raw: String): String {
    val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        .trim('_')
        .take(100)
    return if (cleaned.isNotEmpty()) cleaned else "movie_item"
}

object MovieCategories {
    const val ALL = "All"
    const val NEW_OPEN = "New & Open"
    const val SCI_FI = "Sci-Fi"
    const val HORROR = "Horror"
    const val ANIMATION = "Animation"
    const val COMEDY = "Comedy"
    const val NOIR = "Noir & Mystery"
    const val CLASSICS = "Classics"
    const val WESTERN = "Action & Western"

    val chips = listOf(
        ALL,
        NEW_OPEN,
        SCI_FI,
        HORROR,
        ANIMATION,
        COMEDY,
        NOIR,
        CLASSICS,
        WESTERN
    )
}
