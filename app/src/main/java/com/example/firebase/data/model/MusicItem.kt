package com.example.firebase.data.model

data class MusicItem(
    val id: String = "",
    val title: String = "",
    val artist: String = "",
    val imageUrl: String = "",
    val previewUrl: String? = null // Para escuchar un fragmento
)
