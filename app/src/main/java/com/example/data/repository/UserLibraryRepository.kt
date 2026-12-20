package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.Movie
import com.example.data.model.MovieCategories
import com.example.data.model.UserProfile
import com.example.data.model.WatchProgress
import com.example.data.model.WatchlistItem
import com.example.data.model.sanitizeMovieId
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class UserLibraryRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeWatchlist(userId: String): Flow<List<WatchlistItem>> = flow {
        val path = "users/$userId/watchlist"
        emitAll(
            db.collection("users").document(userId).collection("watchlist")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WatchlistItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeHistory(userId: String): Flow<List<WatchProgress>> = flow {
        val path = "users/$userId/history"
        emitAll(
            db.collection("users").document(userId).collection("history")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WatchProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(userId: String, displayName: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val safeName = displayName.trim().ifBlank { "Viewer" }.take(100)
            val docRef = db.collection("users").document(userId)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "preferredCategory" to MovieCategories.ALL,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val current = snapshot.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (current != null && current.displayName != safeName) {
                    docRef.update(
                        mapOf(
                            "displayName" to safeName,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredCategory(userId: String, category: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val safeCategory = category.trim().ifBlank { MovieCategories.ALL }.take(60)
            val docRef = db.collection("users").document(userId)
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                docRef.update(
                    mapOf(
                        "preferredCategory" to safeCategory,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val safeName = (auth.currentUser?.displayName ?: "Viewer").trim().ifBlank { "Viewer" }.take(100)
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "preferredCategory" to safeCategory,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addToWatchlist(
        userId: String,
        movie: Movie,
        resolvedStreamUrl: String? = null
    ): Result<Unit> {
        val movieId = sanitizeMovieId(movie.sanitizedId)
        val docPath = "users/$userId/watchlist/$movieId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }

            val streamUrl = (resolvedStreamUrl ?: movie.directSources.firstOrNull()?.url ?: "").take(1000)
            val payload = linkedMapOf<String, Any?>(
                "userId" to uid,
                "movieId" to movieId,
                "title" to movie.title.ifBlank { "Untitled Movie" }.take(200),
                "subtitle" to movie.subtitle.take(300),
                "posterUrl" to movie.posterUrl.take(1000),
                "backdropUrl" to movie.backdropUrl.ifBlank { movie.posterUrl }.take(1000),
                "category" to movie.category.ifBlank { MovieCategories.CLASSICS }.take(60),
                "year" to movie.year.coerceIn(1890, 2100).toLong(),
                "durationLabel" to movie.durationLabel.take(40),
                "sourceLabel" to movie.sourceLabel.ifBlank { "Archive.org" }.take(60),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (streamUrl.isNotBlank()) payload["streamUrl"] = streamUrl
            movie.archiveIdentifier?.takeIf { it.isNotBlank() }?.let {
                payload["archiveIdentifier"] = it.take(200)
            }

            @Suppress("UNCHECKED_CAST")
            val filtered = payload.filterValues { it != null } as Map<String, Any>
            val docRef = db.collection("users").document(userId).collection("watchlist").document(movieId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updateMap = filtered.toMutableMap().apply {
                    remove("userId")
                    remove("movieId")
                    remove("createdAt")
                }
                docRef.update(updateMap).await()
            } else {
                docRef.set(filtered).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun removeFromWatchlist(userId: String, movieId: String): Result<Unit> {
        val safeId = sanitizeMovieId(movieId)
        val docPath = "users/$userId/watchlist/$safeId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            db.collection("users").document(userId).collection("watchlist").document(safeId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveWatchProgress(
        userId: String,
        movie: Movie,
        streamUrl: String,
        positionMs: Long,
        durationMs: Long
    ): Result<Unit> {
        val movieId = sanitizeMovieId(movie.sanitizedId)
        val docPath = "users/$userId/history/$movieId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }

            val safePos = positionMs.coerceIn(0L, 86_400_000L)
            val safeDur = durationMs.coerceIn(0L, 86_400_000L)
            val docRef = db.collection("users").document(userId).collection("history").document(movieId)
            val existing = docRef.get().await()

            val base = linkedMapOf<String, Any?>(
                "title" to movie.title.ifBlank { "Untitled Movie" }.take(200),
                "posterUrl" to movie.posterUrl.take(1000),
                "backdropUrl" to movie.backdropUrl.ifBlank { movie.posterUrl }.take(1000),
                "category" to movie.category.ifBlank { MovieCategories.CLASSICS }.take(60),
                "year" to movie.year.coerceIn(1890, 2100).toLong(),
                "durationLabel" to movie.durationLabel.take(40),
                "sourceLabel" to movie.sourceLabel.ifBlank { "Archive.org" }.take(60),
                "positionMs" to safePos,
                "durationMs" to safeDur,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (streamUrl.isNotBlank()) base["streamUrl"] = streamUrl.take(1000)
            movie.archiveIdentifier?.takeIf { it.isNotBlank() }?.let {
                base["archiveIdentifier"] = it.take(200)
            }

            if (existing.exists()) {
                @Suppress("UNCHECKED_CAST")
                docRef.update(base.filterValues { it != null } as Map<String, Any>).await()
            } else {
                base["userId"] = uid
                base["movieId"] = movieId
                base["createdAt"] = FieldValue.serverTimestamp()
                @Suppress("UNCHECKED_CAST")
                docRef.set(base.filterValues { it != null } as Map<String, Any>).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun removeFromHistory(userId: String, movieId: String): Result<Unit> {
        val safeId = sanitizeMovieId(movieId)
        val docPath = "users/$userId/history/$safeId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            db.collection("users").document(userId).collection("history").document(safeId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
