package com.example.firebase.data.remote.model

data class MusicSearchResponse(
    val data: List<TrackDto>
)

data class TrackDto(
    val id: Long,
    val title: String,
    val artist: ArtistDto,
    val album: AlbumDto,
    val preview: String
)

data class ArtistDto(val name: String)
data class AlbumDto(val cover_medium: String)
