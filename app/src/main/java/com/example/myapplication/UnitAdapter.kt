package com.example.myapplication

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class UnitAdapter(
    private val units: List<UnitItem>,
    private val imageRepository: ImageRepository,
    private val onSelect: (UnitItem) -> Unit
) : RecyclerView.Adapter<UnitAdapter.UnitViewHolder>() {

    inner class UnitViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNama: TextView = view.findViewById(R.id.tvNamaUnit)
        val tvHarga: TextView = view.findViewById(R.id.tvHarga)
        val tvStok: TextView = view.findViewById(R.id.tvStok)
        val imgUnit: ImageView = view.findViewById(R.id.imgUnit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UnitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_unit, parent, false)
        return UnitViewHolder(view)
    }

    override fun onBindViewHolder(holder: UnitViewHolder, position: Int) {
        val unit = units[position]

        holder.tvNama.text = unit.nama
        holder.tvHarga.text = "Rp ${unit.harga} / jam"
        holder.tvStok.text = "Stok: ${unit.stok}"

        val bitmap: Bitmap? = imageRepository.getImage(unit.id)

        if (bitmap != null) {
            holder.imgUnit.setImageBitmap(bitmap)
        } else {
            val resId = when (unit.nama.lowercase()) {
                "fazio lux" -> R.drawable.fazio // Contoh mapping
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
        }

        holder.itemView.setOnClickListener {
            if (unit.tersedia && unit.stok > 0) {
                onSelect(unit)
            }
        }
    }

    override fun getItemCount(): Int = units.size
}
