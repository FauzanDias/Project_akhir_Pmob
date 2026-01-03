package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FavoriteAdapter(
    private var items: MutableList<LocationItem>,
    private val onRemove: (LocationItem) -> Unit,
    private val onClick: (LocationItem) -> Unit
) : RecyclerView.Adapter<FavoriteAdapter.FavViewHolder>() {

    inner class FavViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgLogo: ImageView = view.findViewById(R.id.imgLogo)
        val tvNama: TextView = view.findViewById(R.id.tvNama)
        val tvLokasi: TextView = view.findViewById(R.id.tvLokasi)
        val badgeJam: TextView = view.findViewById(R.id.badgeJam)
        val badgeUnit: TextView = view.findViewById(R.id.badgeUnit)
        val btnRemove: ImageButton = view.findViewById(R.id.btnRemove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorite, parent, false)
        return FavViewHolder(view)
    }

    override fun onBindViewHolder(holder: FavViewHolder, position: Int) {
        val item = items[position]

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

        holder.itemView.setOnClickListener { onClick(item) }
        holder.btnRemove.setOnClickListener {
            onRemove(item)
            items.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    override fun getItemCount(): Int = items.size
}
