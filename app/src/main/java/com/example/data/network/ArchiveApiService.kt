package com.example.data.network

import android.util.Log
import com.example.data.model.Movie
import com.example.data.model.MovieCategories
import com.example.data.model.StreamSource
import com.example.data.model.sanitizeMovieId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class ArchiveApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun fetchCollectionMovies(
        query: String,
        category: String,
        sortBy: String = "downloads desc",
        rows: Int = 18
    ): List<Movie> = withContext(Dispatchers.IO) {
        try {
            val url = "https://archive.org/advancedsearch.php".toHttpUrl().newBuilder()
                .addQueryParameter("q", "$query AND mediatype:movies AND format:\"MPEG4\"")
                .addQueryParameter("fl[]", "identifier")
                .addQueryParameter("fl[]", "title")
                .addQueryParameter("fl[]", "description")
                .addQueryParameter("fl[]", "year")
                .addQueryParameter("fl[]", "creator")
                .addQueryParameter("fl[]", "runtime")
                .addQueryParameter("fl[]", "collection")
                .addQueryParameter("sort[]", sortBy)
                .addQueryParameter("rows", rows.toString())
                .addQueryParameter("page", "1")
                .addQueryParameter("output", "json")
                .build()

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "SineBoxAndroid/1.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext emptyList()
                val body = response.body?.string() ?: return@withContext emptyList()
                val root = JSONObject(body)
                val docs = root.optJSONObject("response")?.optJSONArray("docs")
                    ?: return@withContext emptyList()
                parseMovieDocs(docs, category)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Archive search failed for $category: ${e.message}")
            emptyList()
        }
    }

    suspend fun searchMovies(query: String, rows: Int = 30): List<Movie> =
        withContext(Dispatchers.IO) {
            val clean = query.trim().replace(Regex("[^a-zA-Z0-9\\s\\-']"), " ").trim()
            if (clean.length < 2) return@withContext emptyList()
            val luceneQuery =
                "($clean) AND mediatype:movies AND format:\"MPEG4\" AND (collection:feature_films OR collection:SciFi_Horror OR collection:Comedy_Films OR collection:Film_Noir OR collection:animationandcartoons OR collection:moviesandfilms OR collection:opensource_movies)"
            fetchCollectionMovies(
                query = luceneQuery,
                category = MovieCategories.CLASSICS,
                sortBy = "downloads desc",
                rows = rows
            )
        }

    suspend fun resolveStreamSources(identifier: String): List<StreamSource> =
        withContext(Dispatchers.IO) {
            try {
                val url = "https://archive.org/metadata/$identifier"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "SineBoxAndroid/1.0")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@withContext emptyList()
                    val body = response.body?.string() ?: return@withContext emptyList()
                    val root = JSONObject(body)
                    val files = root.optJSONArray("files") ?: return@withContext emptyList()
                    val server = root.optString("d1").ifBlank { root.optString("d2") }
                    val dir = root.optString("dir")

                    val candidates = mutableListOf<Triple<StreamSource, Int, Long>>()
                    for (i in 0 until files.length()) {
                        val file = files.optJSONObject(i) ?: continue
                        val name = file.optString("name")
                        if (!name.endsWith(".mp4", ignoreCase = true)) continue
                        if (name.contains("sample", ignoreCase = true) && name.contains("clip", ignoreCase = true)) continue

                        val format = file.optString("format", "MP4")
                        val sizeBytes = file.optString("size").toLongOrNull() ?: 0L
                        val sizeMb = if (sizeBytes > 0L) sizeBytes / (1024L * 1024L) else null
                        val height = file.optString("height").toIntOrNull() ?: 0
                        val isOriginal = file.optString("source") == "original"

                        val encodedPath = name.split("/").joinToString("/") { segment ->
                            URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
                        }
                        val streamUrl = if (server.isNotBlank() && dir.isNotBlank()) {
                            "https://$server$dir/$encodedPath"
                        } else {
                            "https://archive.org/download/$identifier/$encodedPath"
                        }

                        val qualityLabel = when {
                            height >= 1080 -> "1080p"
                            height >= 720 -> "720p"
                            height >= 480 -> "480p"
                            height > 0 -> "${height}p"
                            name.contains("1080", true) -> "1080p"
                            name.contains("720", true) -> "720p"
                            name.contains("512kb", true) -> "480p"
                            isOriginal -> "HD"
                            else -> "SD"
                        }

                        // Rank streams so reasonably-sized H.264 MP4s play fast and reliably on mobile
                        val score = when {
                            format.contains("h.264", true) && sizeMb != null && sizeMb in 15..950 -> 100
                            format.contains("MPEG4", true) && sizeMb != null && sizeMb in 15..950 -> 90
                            isOriginal && sizeMb != null && sizeMb in 10..1200 -> 80
                            sizeMb != null && sizeMb in 1..2500 -> 60
                            else -> 40
                        } + (if (height in 480..1080) 15 else 0)

                        val label = buildString {
                            append("Archive $qualityLabel")
                            if (sizeMb != null && sizeMb > 0L) {
                                append(" · ${sizeMb}MB")
                            }
                        }

                        candidates.add(
                            Triple(
                                StreamSource(
                                    label = label,
                                    url = streamUrl,
                                    quality = qualityLabel,
                                    format = "MP4",
                                    sizeMb = sizeMb
                                ),
                                score,
                                sizeBytes
                            )
                        )
                    }

                    // Deduplicate by URL and keep top 4 distinct sources
                    val sorted = candidates
                        .distinctBy { it.first.url }
                        .sortedWith(
                            compareByDescending<Triple<StreamSource, Int, Long>> { it.second }
                                .thenBy { if (it.third > 0) it.third else Long.MAX_VALUE }
                        )
                        .take(4)
                        .map { it.first }

                    if (sorted.isNotEmpty()) {
                        sorted
                    } else {
                        // Also try fallback standard Archive.org download path check
                        emptyList()
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Metadata resolve failed for $identifier: ${e.message}")
                emptyList()
            }
        }

    private fun parseMovieDocs(docs: JSONArray, fallbackCategory: String): List<Movie> {
        val result = mutableListOf<Movie>()
        val seenIds = mutableSetOf<String>()

        for (i in 0 until docs.length()) {
            val doc = docs.optJSONObject(i) ?: continue
            val identifier = doc.optString("identifier").trim()
            if (identifier.isBlank() || identifier.length > 160) continue

            val cleanId = sanitizeMovieId(identifier)
            if (!seenIds.add(cleanId)) continue

            val title = extractString(doc.opt("title"))
                .replace(Regex("\\s+"), " ")
                .trim()
                .take(120)
            if (title.isBlank()) continue

            val rawDesc = extractString(doc.opt("description"))
                .replace(Regex("<[^>]*>"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            val description = rawDesc.ifBlank {
                "Free legal streaming movie from the Internet Archive public-domain collection."
            }.take(520)

            val creator = extractString(doc.opt("creator")).trim().take(80)
            val yearRaw = extractString(doc.opt("year"))
            val year = Regex("(19\\d{2}|20\\d{2})").find(yearRaw)?.value?.toIntOrNull()
                ?: Regex("(19\\d{2}|20\\d{2})").find(title)?.value?.toIntOrNull()
                ?: 1960

            val runtimeRaw = extractString(doc.opt("runtime")).trim()
            val durationLabel = formatRuntime(runtimeRaw)

            val thumbUrl = "https://archive.org/services/img/$identifier"
            val subtitle = when {
                creator.isNotBlank() -> "By $creator"
                else -> "Internet Archive · $year"
            }.take(180)

            result.add(
                Movie(
                    id = cleanId,
                    title = title,
                    subtitle = subtitle,
                    description = description,
                    posterUrl = thumbUrl,
                    backdropUrl = thumbUrl,
                    category = fallbackCategory,
                    genres = listOf(fallbackCategory, "Free"),
                    year = year,
                    durationLabel = durationLabel,
                    ratingLabel = if (fallbackCategory == MovieCategories.ANIMATION) "G" else "PG-13",
                    sourceLabel = "Archive.org",
                    archiveIdentifier = identifier,
                    isNew = year >= 2015
                )
            )
        }
        return result
    }

    private fun extractString(value: Any?): String = when (value) {
        null -> ""
        is String -> value
        is JSONArray -> {
            val parts = mutableListOf<String>()
            for (i in 0 until minOf(value.length(), 3)) {
                val item = value.optString(i)
                if (item.isNotBlank()) parts.add(item)
            }
            parts.joinToString(", ")
        }
        else -> value.toString()
    }

    private fun formatRuntime(raw: String): String {
        if (raw.isBlank()) return "Full Movie"
        val clean = raw.replace(Regex("[^0-9:]"), "")
        val parts = clean.split(":").mapNotNull { it.toIntOrNull() }
        return when (parts.size) {
            3 -> if (parts[0] > 0) "${parts[0]}h ${parts[1]}m" else "${parts[1]}m"
            2 -> if (parts[0] >= 60) "${parts[0] / 60}h ${parts[0] % 60}m" else "${parts[0]}m"
            1 -> if (parts[0] in 1..400) "${parts[0]}m" else "Full Movie"
            else -> raw.take(16)
        }
    }

    private companion object {
        const val TAG = "ArchiveApiClient"
    }
}
