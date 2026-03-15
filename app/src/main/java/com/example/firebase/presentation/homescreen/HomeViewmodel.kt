package com.example.firebase.presentation.homescreen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebase.data.model.Artist
import com.example.firebase.data.model.Player
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class HomeViewmodel : ViewModel() {
    private var db: FirebaseFirestore = Firebase.firestore
    private var database: FirebaseDatabase = Firebase.database

    private val _artist = MutableStateFlow<List<Artist>>(emptyList())
    val artist: StateFlow<List<Artist>> = _artist

    private val _player = MutableStateFlow<Player?>(null)
    val player: StateFlow<Player?> = _player

    init {
        getArtists()
        getPlayer()
    }

    private fun collectPlayer(): Flow<DataSnapshot> = callbackFlow {
        val listener = object: ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot).isSuccess
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        val ref = database.reference.child("player")
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    private fun getPlayer() {
        viewModelScope.launch {
            collectPlayer().collect {
                val playerValue = it.getValue(Player::class.java)
                _player.value = playerValue
            }
        }
    }

    private fun getArtists() {
        viewModelScope.launch {
            val result: List<Artist> = withContext(Dispatchers.IO) {
                getAllArtists()
            }
            _artist.value = result
        }
    }

    private suspend fun getAllArtists(): List<Artist> {
        return try {
            db.collection("artists").get().await().documents.mapNotNull { snapshot ->
                snapshot.toObject(Artist::class.java)
            }
        } catch (e: Exception) {
            Log.e("HomeViewmodel", "Error fetching artists", e)
            emptyList()
        }
    }

    fun onPlaySelected() {
        val current = _player.value
        if (current != null) {
            val updatedPlayer = current.copy(play = !(current.play ?: false))
            database.reference.child("player").setValue(updatedPlayer)
        }
    }

    fun onCancelSelected() {
        database.reference.child("player").setValue(null)
    }

    fun addPlayer(artist: Artist) {
        val newPlayer = Player(artist = artist, play = true)
        database.reference.child("player").setValue(newPlayer)
    }

    fun getRandomRecommendation() {
        val currentArtists = _artist.value
        if (currentArtists.isNotEmpty()) {
            val randomArtist = currentArtists.random()
            addPlayer(randomArtist)
        }
    }
}