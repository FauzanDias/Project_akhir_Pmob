package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BookingAdapter(
    private val items: MutableList<BookingItem>,
    private val onRemove: (BookingItem) -> Unit,
    private val onItemClick: (BookingItem) -> Unit
) : RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {

    inner class BookingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvToko: TextView = view.findViewById(R.id.tvToko)
        val tvUnit: TextView = view.findViewById(R.id.tvUnit)
        val tvPenyewa: TextView = view.findViewById(R.id.tvPenyewa)
        val tvWaktu: TextView = view.findViewById(R.id.tvWaktu)
        val tvTotal: TextView = view.findViewById(R.id.tvTotal)
        val imgUnit: ImageView = view.findViewById(R.id.imgUnit)
        val btnRemove: ImageButton = view.findViewById(R.id.btnRemove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val item = items[position]

        holder.tvToko.text = item.tokoNama
        holder.tvUnit.text = item.unitNama
        holder.tvPenyewa.text = "Penyewa: ${item.namaPenyewa}"
        holder.tvWaktu.text = "${item.tanggal} • ${item.jamMulai} - ${item.jamSelesai}"
        holder.tvTotal.text = "Rp ${item.totalHarga}"

        val resId = when (item.unitNama.lowercase()) {
            "fazio lux" -> R.drawable.fazio
            "fazzio youth" -> R.drawable.fazzioyth
            "beat pop" -> R.drawable.beat
            "scoopy kuromi" -> R.drawable.scoopy
            "mio m3" -> R.drawable.mio
            "avanza veloz", "toyota veloz" -> R.drawable.veloz
            "xpander cross" -> R.drawable.xpander
            "daihatsu ayla" -> R.drawable.ayla
            "bmw ix1" -> R.drawable.bmw
            "mclaren 720s" -> R.drawable.mclaren
            "rush gr" -> R.drawable.rush
            "beat deluxe" -> R.drawable.beatdeluxe
            "momoki" -> R.drawable.momoki
            "bmx" -> R.drawable.bmx
            "polygon urbano" -> R.drawable.polygon
            "united cora" -> R.drawable.united
            else -> R.mipmap.ic_launcher
        }
        holder.imgUnit.setImageResource(resId)

        holder.btnRemove.setOnClickListener {
            onRemove(item)
        }

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = items.size
}
