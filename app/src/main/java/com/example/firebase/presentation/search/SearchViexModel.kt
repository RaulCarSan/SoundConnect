package com.example.firebase.presentation.search

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebase.data.entitys.FavoriteEntity
import com.example.firebase.data.entitys.MusicTagEntity
import com.example.firebase.data.local.AppDatabase
import com.example.firebase.data.remote.ApiService
import com.example.firebase.data.remote.model.TrackDto
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class SearchViewModel(application: Application) : AndroidViewModel(application) {
    private val favoriteDao = AppDatabase.getDatabase(application).favoriteDao()
    private val randomGenres = listOf("Rock", "Pop", "Techno", "Indie", "Jazz", "Reggaeton", "Metal")

    private val musicTagDao = AppDatabase.getDatabase(getApplication()).musicTagDao()

    fun saveForMap(track: TrackDto, latitude: Double, longitude: Double) {
        viewModelScope.launch {
            val tag = MusicTagEntity(
                songTitle = track.title,
                artist = track.artist.name,
                latitude = latitude,
                longitude = longitude
            )
            musicTagDao.insertTag(tag)
        }
    }

    private val api = Retrofit.Builder()
        .baseUrl("https://api.deezer.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)

    var query by mutableStateOf("")
    var searchResults = mutableStateListOf<TrackDto>()
    var isLoading by mutableStateOf(false)

    fun search() {
        if (query.isBlank()) return
        viewModelScope.launch {
            isLoading = true
            try {
                val response = api.searchTracks(query)
                searchResults.clear()
                searchResults.addAll(response.data)
            } catch (e: Exception) {
            } finally {
                isLoading = false
            }
        }
    }

    fun toggleFavorite(track: TrackDto) {
        viewModelScope.launch {
            val isFav = favoriteDao.isFavorite(track.id)

            val favorite = FavoriteEntity(
                id = track.id,
                title = track.title,
                artistName = track.artist.name,
                albumCover = track.album.cover_medium
            )

            if (isFav) {
                favoriteDao.deleteFavorite(favorite)
            } else {
                favoriteDao.insertFavorite(favorite)
            }
        }
    }
    fun searchRandomRecommendation() {
        val randomQuery = randomGenres.random()
        query = "Recomendación: $randomQuery"
        search()
    }

}