package com.example.firebase.presentation.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.firebase.data.remote.model.TrackDto
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import com.example.firebase.data.model.MusicTag
import com.example.firebase.presentation.map.MapViewModel

@Composable
fun SearchMusicScreen(
    viewModel: SearchViewModel,
    mapViewModel: MapViewModel
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Buscar Música", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = viewModel.query,
            onValueChange = { viewModel.query = it },
            label = { Text("Nombre de canción o artista") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                Button(onClick = { viewModel.search() }) {
                    Text("Ir")
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(viewModel.searchResults) { track ->
                TrackItem(
                    track = track,
                    onFavoriteClick = { viewModel.toggleFavorite(track) },
                    onClick = {
                        val lat = mapViewModel.currentLatitude ?: 0.0
                        val lng = mapViewModel.currentLongitude ?: 0.0
                        mapViewModel.addMusicTag(
                            MusicTag(
                                songTitle = track.title,
                                artist = track.artist.name,
                                latitude = lat,
                                longitude = lng
                            )
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun TrackItem(track: TrackDto, onFavoriteClick: () -> Unit, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = track.album.cover_medium,
                contentDescription = null,
                modifier = Modifier.size(50.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(track.title, style = MaterialTheme.typography.titleMedium)
                Text(track.artist.name, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = "Añadir a favoritos",
                    tint = Color.Red
                )
            }
        }
    }
}
