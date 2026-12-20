package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val preferredCategory: String = MovieCategories.ALL,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WatchlistItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val movieId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val posterUrl: String = "",
    val backdropUrl: String = "",
    val streamUrl: String = "",
    val archiveIdentifier: String = "",
    val category: String = MovieCategories.CLASSICS,
    val year: Long = 2000L,
    val durationLabel: String = "",
    val sourceLabel: String = "Archive.org",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toMovie(): Movie = Movie(
        id = movieId.ifBlank { id },
        title = title,
        subtitle = subtitle,
        description = subtitle,
        posterUrl = posterUrl,
        backdropUrl = backdropUrl.ifBlank { posterUrl },
        category = category,
        genres = listOf(category),
        year = year.toInt(),
        durationLabel = durationLabel.ifBlank { "Full Movie" },
        sourceLabel = sourceLabel,
        archiveIdentifier = archiveIdentifier.takeIf { it.isNotBlank() },
        directSources = if (streamUrl.isNotBlank()) {
            listOf(StreamSource(label = "$sourceLabel MP4", url = streamUrl, quality = "HD"))
        } else {
            emptyList()
        }
    )
}

@Keep
@IgnoreExtraProperties
data class WatchProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val movieId: String = "",
    val title: String = "",
    val posterUrl: String = "",
    val backdropUrl: String = "",
    val streamUrl: String = "",
    val archiveIdentifier: String = "",
    val category: String = MovieCategories.CLASSICS,
    val year: Long = 2000L,
    val durationLabel: String = "",
    val sourceLabel: String = "Archive.org",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) {
            (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

    fun toMovie(): Movie = Movie(
        id = movieId.ifBlank { id },
        title = title,
        subtitle = "Resume from ${formatPlaybackTime(positionMs)}",
        description = "Continue watching $title from where you left off.",
        posterUrl = posterUrl,
        backdropUrl = backdropUrl.ifBlank { posterUrl },
        category = category,
        genres = listOf(category),
        year = year.toInt(),
        durationLabel = durationLabel.ifBlank { "Full Movie" },
        sourceLabel = sourceLabel,
        archiveIdentifier = archiveIdentifier.takeIf { it.isNotBlank() },
        directSources = if (streamUrl.isNotBlank()) {
            listOf(StreamSource(label = "$sourceLabel MP4", url = streamUrl, quality = "HD"))
        } else {
            emptyList()
        }
    )
}

fun formatPlaybackTime(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}
