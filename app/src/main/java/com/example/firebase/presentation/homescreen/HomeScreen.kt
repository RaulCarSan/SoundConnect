package com.example.firebase.presentation.homescreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.firebase.data.model.Artist
import com.example.firebase.data.model.Player
import com.example.firebase.ui.theme.Black
import com.example.firebase.ui.theme.Purple40
import com.example.firebase.R

@Composable
fun HomeScreen(
    viewmodel: HomeViewmodel,
    navigateToMap: () -> Unit,
    navigateToChat: () -> Unit,
    navigateToSearch: () -> Unit
) {
    val artistsState: State<List<Artist>> = viewmodel.artist.collectAsState()
    val player: Player? by viewmodel.player.collectAsState()

    Column(
        Modifier
            .fillMaxSize()
            .background(Black)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ButtonNav(icon = R.drawable.ic_search, label = "Buscar", onClick = navigateToSearch)
            Spacer(modifier = Modifier.weight(1f))
            ButtonNav(icon = R.drawable.ic_map, label = "Mapa", onClick = navigateToMap)
            Spacer(modifier = Modifier.weight(1f))
            ButtonNav(icon = R.drawable.ic_chat, label = "Chat", onClick = navigateToChat)
        }

        Text(
            "Popular artist",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            modifier = Modifier.padding(16.dp)
        )

        LazyRow {
            items(artistsState.value) { artist ->
                ArtistItem(artist = artist, onItemSelected = { viewmodel.addPlayer(artist) })
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .background(Purple40.copy(alpha = 0.2f))
                .clickable { viewmodel.getRandomRecommendation() },
            contentAlignment = Alignment.Center
        ) {
            Text("¡Agita el móvil para una recomendación!", color = Color.Gray, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.weight(1f))

        player?.let {
            PlayerComponent(it, { viewmodel.onPlaySelected() }, { viewmodel.onCancelSelected() })
        }
    }
}

@Composable
fun ArtistItem(artist: Artist, onItemSelected: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(8.dp)
            .clickable { onItemSelected() }
    ) {
        AsyncImage(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape),
            model = artist.image,
            contentDescription = "Artists image",
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = artist.name ?: "Desconocido", color = Color.White, fontSize = 12.sp)
    }
}

@Composable
fun PlayerComponent(player: Player, onPlaySelected: () -> Unit, onCancelSelected: () -> Unit) {
    val icon = if (player.play == true) R.drawable.ic_pause else R.drawable.ic_play

    Row(
        Modifier
            .height(60.dp)
            .fillMaxWidth()
            .background(Purple40),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = player.artist?.name ?: "Sin nombre",
            modifier = Modifier.padding(horizontal = 12.dp),
            color = Color.White
        )
        Spacer(modifier = Modifier.weight(1f))
        Image(
            painter = painterResource(id = icon),
            contentDescription = "play/pause",
            modifier = Modifier
                .size(40.dp)
                .clickable { onPlaySelected() }
        )
        Image(
            painter = painterResource(id = R.drawable.ic_close),
            contentDescription = "Close",
            modifier = Modifier
                .size(40.dp)
                .clickable { onCancelSelected() }
        )
    }
}

@Composable
fun ButtonNav(icon: Int, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Image(
            painter = painterResource(id = icon),
            contentDescription = label,
            modifier = Modifier.size(30.dp)
        )
        Text(label, color = Color.White, fontSize = 10.sp)
    }
}