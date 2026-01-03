package com.example.myapplication

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class FavoritFragment : Fragment() {

    private lateinit var rv: RecyclerView
    private lateinit var tvMode: TextView
    private lateinit var tvEmpty: TextView
    private lateinit var switchMode: Switch
    private lateinit var favoriteManager: FavoriteManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.fragment_favorit, container, false)

        rv = view.findViewById(R.id.rvFavorit)
        tvMode = view.findViewById(R.id.tvMode)
        tvEmpty = view.findViewById(R.id.tvEmpty)
        switchMode = view.findViewById(R.id.switchMode)

        rv.layoutManager = LinearLayoutManager(requireContext())
        favoriteManager = FavoriteManager(requireContext())

        showFavorit()

        switchMode.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                tvMode.text = "Booking"
                showBooking()
            } else {
                tvMode.text = "Favorit"
                showFavorit()
            }
        }

        return view
    }

    private fun showFavorit() {
        val items = favoriteManager.getFavorites()

        if (items.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            rv.visibility = View.GONE
            tvEmpty.text = "Belum ada favorit"
            return
        }

        tvEmpty.visibility = View.GONE
        rv.visibility = View.VISIBLE

        rv.adapter = FavoriteAdapter(
            items = items.toMutableList(),
            onRemove = {
                favoriteManager.removeFavorite(it.id)
                showFavorit()
            },
            onClick = {}
        )
    }

    private fun showBooking() {
        FirebaseFirestore.getInstance()
            .collection("bookings")
            .get()
            .addOnSuccessListener { result ->

                val bookings = result.documents.map {
                    BookingItem(
                        id = it.id,
                        tokoNama = it.getString("tokoNama") ?: "",
                        unitNama = it.getString("unitNama") ?: "",
                        namaPenyewa = it.getString("namaPenyewa") ?: "",
                        tanggal = it.getString("tanggal") ?: "",
                        jamMulai = it.getString("jamMulai") ?: "",
                        jamSelesai = it.getString("jamSelesai") ?: "",
                        totalHarga = it.getLong("totalHarga") ?: 0
                    )
                }.toMutableList()

                if (bookings.isEmpty()) {
                    tvEmpty.visibility = View.VISIBLE
                    rv.visibility = View.GONE
                    tvEmpty.text = "Belum ada booking"
                    return@addOnSuccessListener
                }

                tvEmpty.visibility = View.GONE
                rv.visibility = View.VISIBLE

                rv.adapter = BookingAdapter(
                    items = bookings,
                    onRemove = { booking ->
                        FirebaseFirestore.getInstance()
                            .collection("bookings")
                            .document(booking.id)
                            .delete()
                            .addOnSuccessListener {
                                showBooking()
                            }
                    },
                    onItemClick = { booking ->
                        showBookingTicket(booking)
                    }
                )
            }
    }

    private fun showBookingTicket(booking: BookingItem) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_booking_ticket, null)
        val dialog = AlertDialog.Builder(requireContext(), android.R.style.Theme_Material_Light_NoActionBar_Fullscreen)
            .setView(dialogView)
            .create()

        dialogView.findViewById<TextView>(R.id.tvTicketToko).text = booking.tokoNama
        dialogView.findViewById<TextView>(R.id.tvTicketUnitNama).text = booking.unitNama
        dialogView.findViewById<TextView>(R.id.tvTicketPenyewa).text = booking.namaPenyewa
        dialogView.findViewById<TextView>(R.id.tvTicketWaktu).text = "${booking.tanggal} • ${booking.jamMulai} - ${booking.jamSelesai}"
        dialogView.findViewById<TextView>(R.id.tvTicketTotal).text = "Rp ${booking.totalHarga}"

        val imgUnit = dialogView.findViewById<ImageView>(R.id.imgTicketUnit)
        val resId = when (booking.unitNama.lowercase()) {
            "fazio lux" -> R.drawable.fazio
            "fazzio youth" -> R.drawable.fazzioyth// Contoh mapping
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
        imgUnit.setImageResource(resId)

        dialogView.findViewById<Button>(R.id.btnCloseTicket).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}
