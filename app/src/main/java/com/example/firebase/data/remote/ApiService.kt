package com.example.firebase.data.remote

import com.example.firebase.data.remote.model.MusicSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("search")
    suspend fun searchTracks(@Query("q") query: String): MusicSearchResponse
}