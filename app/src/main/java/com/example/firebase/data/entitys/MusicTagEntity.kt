package com.example.firebase.data.entitys

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "music_tags")
data class MusicTagEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val songTitle: String,
    val artist: String,
    val latitude: Double,
    val longitude: Double
)