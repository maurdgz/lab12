package com.example.lab12maps

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState

@Composable
fun MapScreen() {
    val Arequipa = LatLng(-16.398866, -71.536961)
    val Yura = LatLng(-16.2520984, -71.6836503)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(Arequipa, 11f)
    }

    // ✅ Contexto para verificar permisos
    val context = LocalContext.current
    val hasPermission = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    // ✅ API Key
    val apiKey = "TU_API_KEY_AQUI"

    // ✅ Variable para almacenar los puntos de la ruta
    var routePoints by remember { mutableStateOf<List<LatLng>>(emptyList()) }

    // ✅ Efecto lanzado para obtener la ruta
    LaunchedEffect(Unit) {
        val points = getRoutePoints(
            "${Arequipa.latitude},${Arequipa.longitude}",
            "${Yura.latitude},${Yura.longitude}",
            apiKey
        )
        routePoints = points.map { LatLng(it.first, it.second) }
    }

    // ✅ Mapa principal
    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        properties = MapProperties(isMyLocationEnabled = hasPermission) // Evita crash sin permiso
    ) {
        Marker(
            state = rememberMarkerState(position = Arequipa),
            title = "Arequipa"
        )
        Marker(
            state = rememberMarkerState(position = Yura),
            title = "Yura"
        )

        if (routePoints.isNotEmpty()) {
            Polyline(points = routePoints, color = Color.Blue, width = 5f)
        }
    }
}
