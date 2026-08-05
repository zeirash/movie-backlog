package com.example.moviebacklog.data.supabase.model

import com.example.moviebacklog.domain.model.MediaItem
import com.example.moviebacklog.domain.model.MediaType
import com.example.moviebacklog.domain.model.WatchStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MediaItemRow(
    @SerialName("firestore_id") val firestoreId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("id") val id: String,
    @SerialName("type") val type: String,
    @SerialName("title") val title: String,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("overview") val overview: String = "",
    @SerialName("year") val year: String = "",
    @SerialName("status") val status: String,
    @SerialName("is_favorite") val isFavorite: Boolean = false,
    @SerialName("added_at") val addedAt: Long
) {
    fun toDomain() = MediaItem(
        id = id,
        type = MediaType.valueOf(type),
        title = title,
        posterPath = posterPath,
        backdropPath = backdropPath,
        overview = overview,
        year = year,
        status = WatchStatus.valueOf(status),
        isFavorite = isFavorite,
        addedAt = addedAt,
        userId = userId
    )
}

fun MediaItem.toRow() = MediaItemRow(
    firestoreId = firestoreId,
    userId = userId,
    id = id,
    type = type.name,
    title = title,
    posterPath = posterPath,
    backdropPath = backdropPath,
    overview = overview,
    year = year,
    status = status.name,
    isFavorite = isFavorite,
    addedAt = addedAt
)
