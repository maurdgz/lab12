package com.example.lab12maps

import org.json.JSONObject
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun getRoutePoints(origin: String, destination: String, apiKey: String): List<Pair<Double, Double>> {
    val urlString = "https://maps.googleapis.com/maps/api/directions/json?origin=$origin&destination=$destination&key=$apiKey"
    return withContext(Dispatchers.IO) {
        try {
            val response = URL(urlString).readText()
            val json = JSONObject(response)
            val routes = json.getJSONArray("routes")

            // ✅ Previene error si no hay rutas
            if (routes.length() == 0) {
                println("⚠️ No se encontraron rutas para la dirección proporcionada.")
                return@withContext emptyList()
            }

            val points = mutableListOf<Pair<Double, Double>>()
            val legs = routes.getJSONObject(0)
                .getJSONArray("legs")
                .getJSONObject(0)
                .getJSONArray("steps")

            for (i in 0 until legs.length()) {
                val start = legs.getJSONObject(i).getJSONObject("start_location")
                val lat = start.getDouble("lat")
                val lng = start.getDouble("lng")
                points.add(lat to lng)
            }
            points
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
