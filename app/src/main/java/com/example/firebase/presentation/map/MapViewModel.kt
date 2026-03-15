package com.example.firebase.presentation.map

import android.annotation.SuppressLint
import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebase.data.model.MusicTag
import com.google.android.gms.location.LocationServices
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MapViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Firebase.firestore
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(application)
    var currentLatitude: Double? = null
    var currentLongitude: Double? = null

    private val _tags = MutableStateFlow<List<MusicTag>>(emptyList())
    val tags: StateFlow<List<MusicTag>> = _tags

    init {
        loadMusicTags()
        updateCurrentLocation()
    }

    private fun loadMusicTags() {
        db.collection("music_tags").addSnapshotListener { snapshot, _ ->
            snapshot?.let {
                val list = it.documents.mapNotNull { doc ->
                    doc.toObject(MusicTag::class.java)?.copy(id = doc.id)
                }
                _tags.value = list
            }
        }
    }

    fun addMusicTag(tag: MusicTag) {
        viewModelScope.launch {
            try {
                db.collection("music_tags").add(tag).await()
                Log.d("MapViewModel", "Music tag guardado: ${tag.songTitle}")
            } catch (e: Exception) {
                Log.e("MapViewModel", "Error al guardar tag", e)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun updateCurrentLocation() {
        // Llamar solo después de verificar permisos en la UI
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            location?.let {
                currentLatitude = it.latitude
                currentLongitude = it.longitude
                Log.d("MapViewModel", "Ubicación actual: $currentLatitude, $currentLongitude")
            }
        }.addOnFailureListener {
            Log.e("MapViewModel", "Error obteniendo ubicación", it)
        }
    }
}