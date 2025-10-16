package com.example.geolocalizacion2

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryItem (
    val latitude: Double,
    val longitude: Double,
    // Genera la marca de tiempo automáticamente
    val timestamp: String = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
)