package com.example.firebase.data.model

import com.google.firebase.firestore.PropertyName

data class MusicTag(
    var id: String = "",
    @get:PropertyName("song_title")
    @set:PropertyName("song_title")
    var songTitle: String = "",
    var artist: String = "",
    var latitude: Double = 0.0,
    var longitude: Double = 0.0,
    @get:PropertyName("user_email")
    @set:PropertyName("user_email")
    var userEmail: String = "",
    var timestamp: Long = System.currentTimeMillis()
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "song_title" to songTitle,
            "artist" to artist,
            "latitude" to latitude,
            "longitude" to longitude,
            "user_email" to userEmail,
            "timestamp" to timestamp
        )
    }
}
