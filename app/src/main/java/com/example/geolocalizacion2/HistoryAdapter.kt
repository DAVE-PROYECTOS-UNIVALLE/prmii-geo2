package com.example.geolocalizacion2

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * Adaptador para mostrar el historial de ubicaciones en un RecyclerView.
 */
class HistoryAdapter(private val dataSet: List<HistoryItem>) :
    RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // Usa el layout simple de Android (simple_list_item_2) que tiene dos TextViews
        val latLngText: TextView = view.findViewById(android.R.id.text1)
        val timeText: TextView = view.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = dataSet[position]

        // Formato para mostrar las coordenadas con 4 decimales
        val lat = String.format("%.4f", item.latitude)
        val lng = String.format("%.4f", item.longitude)

        holder.latLngText.text = "Lat: $lat, Lng: $lng"
        holder.timeText.text = "Guardado a las: ${item.timestamp}"
    }

    override fun getItemCount() = dataSet.size
}