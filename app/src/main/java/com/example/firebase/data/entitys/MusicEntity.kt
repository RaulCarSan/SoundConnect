package com.example.firebase.data.entitys

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "music_favorites")
data class MusicEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val imageUrl: String,
    val latitude: Double? = null,
    val longitude: Double? = null
)