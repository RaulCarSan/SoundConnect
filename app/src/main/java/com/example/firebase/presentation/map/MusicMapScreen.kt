package com.example.firebase.presentation.map

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebase.data.model.MusicTag
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@Composable
fun MusicMapScreen(viewModel: MapViewModel = viewModel()) {
    val context = LocalContext.current
    val tags by viewModel.tags.collectAsState()
    var hasLocationPermission by remember { mutableStateOf(false) }
    var currentLocation by remember { mutableStateOf<LatLng?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLocationPermission = granted
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.lastLocation.addOnSuccessListener { loc: Location? ->
                loc?.let {
                    currentLocation = LatLng(it.latitude, it.longitude)
                }
            }
        }
    }

    val properties = remember(hasLocationPermission) {
        MapProperties(isMyLocationEnabled = hasLocationPermission)
    }
    val uiSettings = remember(hasLocationPermission) {
        MapUiSettings(myLocationButtonEnabled = hasLocationPermission)
    }

    val cameraPositionState = rememberCameraPositionState {
        currentLocation?.let { position = CameraPosition.fromLatLngZoom(it, 15f) }
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        properties = properties,
        uiSettings = uiSettings,
        cameraPositionState = cameraPositionState,
        onMapClick = { latLng ->
            viewModel.addMusicTag(
                MusicTag(
                    latitude = latLng.latitude,
                    longitude = latLng.longitude,
                    songTitle = "Canción actual",
                    artist = "Artista actual"
                )
            )
        }
    ) {
        tags.forEach { tag ->
            Marker(
                state = MarkerState(LatLng(tag.latitude, tag.longitude)),
                title = tag.songTitle,
                snippet = "Artista: ${tag.artist}"
            )
        }
    }

    LaunchedEffect(currentLocation, tags) {
        currentLocation?.let { loc ->
            tags.forEach { tag ->
                val distance = FloatArray(1)
                Location.distanceBetween(
                    loc.latitude, loc.longitude,
                    tag.latitude, tag.longitude,
                    distance
                )
                if (distance[0] < 50) { // a menos de 50 metros
                    Log.d("MusicMap", "¡Estás cerca de: ${tag.songTitle} de ${tag.artist}!")
                }
            }
        }
    }
}