package com.example.geolocalizacion2

import android.location.Location
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import kotlin.random.Random
import android.Manifest
import android.content.pm.PackageManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.SupportMapFragment


class MainActivity : AppCompatActivity(), OnMapReadyCallback,
    GoogleMap.OnMapClickListener, GoogleMap.OnMapLongClickListener {

    private lateinit var map: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // Componentes de la "Tabla Dinámica"
    private val locationHistory = mutableListOf<HistoryItem>()
    private lateinit var historyRecyclerView: RecyclerView
    private lateinit var historyAdapter: HistoryAdapter

    // Contrato para gestionar la solicitud de permisos de ubicación
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            setupMapAndLocation()
        } else {
            Toast.makeText(this, "Permiso de ubicación denegado. 🚫", Toast.LENGTH_LONG).show()
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
// --- Tarea 1: Inicializar el cliente de ubicación ---
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // --- Tarea 2: Inicializar el RecyclerView y su Adaptador ---
        // Debes obtener las vistas del layout. Asegúrate que R.id.history_recycler_view exista.
        historyRecyclerView = findViewById(R.id.history_recycler_view)
        historyAdapter = HistoryAdapter(locationHistory)
        historyRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = historyAdapter
        }

        // --- Tarea 3: Obtener el mapa de forma asíncrona ---
        // Debes obtener el fragmento del mapa. Asegúrate que R.id.map exista.
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }
    private fun setupMapAndLocation() {
        try {
            map.isMyLocationEnabled = true
            getDeviceLocation()
        } catch (e: SecurityException) {
            Log.e("MainActivity", "Permiso no concedido para mostrar ubicación.", e)
        }
    }
    private fun getDeviceLocation() {
        try {
            fusedLocationClient.lastLocation.addOnCompleteListener(this) { task ->
                if (task.isSuccessful && task.result != null) {
                    val lastKnownLocation: Location = task.result!!
                    val currentLatLng = LatLng(lastKnownLocation.latitude, lastKnownLocation.longitude)

                    // Mover la cámara a la ubicación actual
                    map.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
                } else {
                    Log.d("MainActivity", "Ubicación actual es nula.")
                    // Ubicación por defecto
                    map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(-16.29, -63.58), 5f))
                }
            }
        } catch (e: SecurityException) {
            Log.e("Exception", "No se pudo obtener la ubicación", e)
        }
    }
    // --- PERMISOS Y UBICACIÓN ACTUAL ---

    private fun checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            setupMapAndLocation()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    override fun onMapReady(p0: GoogleMap) {
        map = p0

        // Configurar Listeners
        map.setOnMapClickListener(this)
        map.setOnMapLongClickListener(this)

        // Revisar y solicitar permisos
        checkLocationPermission()
    }

    override fun onMapClick(p0: LatLng) {
        // Generar una pequeña variación aleatoria
        val randomLat = p0.latitude + (Random.nextDouble() - 0.5) * 0.005
        val randomLng = p0.longitude + (Random.nextDouble() - 0.5) * 0.005
        val randomLatLng = LatLng(randomLat, randomLng)

        // Agregar el marcador
        map.addMarker(
            MarkerOptions()
                .position(p0) // <-- Usamos directamente la posición del clic
                .title("¡Marcador de Clic! 🖱️")
            // Si tienes iconos personalizados (como en la respuesta anterior):
            // .icon(randomMarkerIcon)
        )

        Toast.makeText(this, "Marker Aleatorio generado.", Toast.LENGTH_SHORT).show()
    }

    override fun onMapLongClick(p0: LatLng) {
        // Crear el nuevo ítem de historial
        val newItem = HistoryItem(p0.latitude, p0.longitude)

        // 3. Guardar en el historial y actualizar la "tabla dinámica"
        locationHistory.add(0, newItem) // Añadir al inicio
        historyAdapter.notifyItemInserted(0)
        historyRecyclerView.scrollToPosition(0)

        // 4. Agregar un marcador para confirmar la ubicación guardada
        map.addMarker(
            MarkerOptions()
                .position(p0)
                .title("UBICACIÓN GUARDADA ✅")
                .snippet("Toca aquí para ver el historial.")
        )

        Toast.makeText(this, "Coordenadas guardadas en el historial.", Toast.LENGTH_SHORT).show()
    }
}