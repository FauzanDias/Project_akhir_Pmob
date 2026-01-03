package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LocationAdapter(
    private var locations: List<LocationItem>,
    private val onItemClick: (LocationItem) -> Unit
) : RecyclerView.Adapter<LocationAdapter.LocationViewHolder>() {

    private val fullList: List<LocationItem> = locations.toList()

    inner class LocationViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgLogo: ImageView = view.findViewById(R.id.imgLogo)
        val tvNama: TextView = view.findViewById(R.id.tvNama)
        val tvLokasi: TextView = view.findViewById(R.id.tvLokasi)
        val badgeJam: TextView = view.findViewById(R.id.badgeJam)
        val badgeUnit: TextView = view.findViewById(R.id.badgeUnit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LocationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_location, parent, false)
        return LocationViewHolder(view)
    }

    override fun onBindViewHolder(holder: LocationViewHolder, position: Int) {
        val item = locations[position]

        val imageRes = when (item.id) {
            "r1" -> R.drawable.r1
            "r2" -> R.drawable.r2
            "r3" -> R.drawable.r3
            "r4" -> R.drawable.r5
            "r5" -> R.drawable.r4
            "r6" -> R.drawable.r6
            "r7" -> R.drawable.r7
            "r8" -> R.drawable.r8
            else -> R.mipmap.ic_launcher
        }
        
        holder.imgLogo.setImageResource(imageRes)
        holder.tvNama.text = item.nama
        holder.tvLokasi.text = item.lokasi
        holder.badgeJam.text = item.jam
        holder.badgeUnit.text = item.unit.joinToString(" • ")

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = locations.size

    fun filter(keyword: String) {
        val key = keyword.lowercase()

        locations = if (key.isBlank()) {
            fullList
        } else {
            fullList.filter {
                it.nama.lowercase().contains(key) ||
                        it.lokasi.lowercase().contains(key) ||
                        it.jam.lowercase().contains(key) ||
                        it.unit.any { u -> u.lowercase().contains(key) }
            }
        }
        notifyDataSetChanged()
    }
}
