package com.example.myapplication

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView

class DetailTokoFragment : Fragment() {

    private lateinit var favoriteManager: FavoriteManager
    private lateinit var btnTandai: Button
    private lateinit var btnBooking: Button
    private lateinit var lokasiItem: LocationItem

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_detail_toko, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        favoriteManager = FavoriteManager(requireContext())

        btnTandai = view.findViewById(R.id.btnTandai)
        btnBooking = view.findViewById(R.id.btnBooking)

        lokasiItem = LocationItem(
            id = arguments?.getString("id") ?: "",
            nama = arguments?.getString("nama") ?: "",
            lokasi = arguments?.getString("lokasi") ?: "",
            lat = arguments?.getDouble("lat") ?: 0.0,
            lng = arguments?.getDouble("lng") ?: 0.0,
            logoRes = 0,
            unit = arguments?.getStringArrayList("unit") ?: emptyList(),
            jam = arguments?.getString("jam") ?: ""
        )

        view.findViewById<TextView>(R.id.tvNamaToko).text = lokasiItem.nama
        view.findViewById<TextView>(R.id.tvAlamat).text = lokasiItem.lokasi

        val imgToko = view.findViewById<ImageView>(R.id.imgLogoToko)
        imgToko.setImageResource(getTokoImage(lokasiItem.id))

        updateButtonState()

        btnTandai.setOnClickListener {
            if (favoriteManager.isFavorite(lokasiItem.id)) {
                favoriteManager.removeFavorite(lokasiItem.id)
            } else {
                favoriteManager.addFavorite(lokasiItem)
            }
            updateButtonState()
        }

        btnBooking.setOnClickListener {
            BookingBottomSheet().apply {
                arguments = Bundle().apply {
                    putString("tokoId", lokasiItem.id)
                    putString("tokoNama", lokasiItem.nama)
                    putString("unitCollection", "u1")
                }
            }.show(parentFragmentManager, "booking")
        }
    }

    private fun updateButtonState() {
        if (favoriteManager.isFavorite(lokasiItem.id)) {
            btnTandai.text = "Ditandai"
            btnTandai.alpha = 0.7f
        } else {
            btnTandai.text = "Tandai"
            btnTandai.alpha = 1f
        }
    }

    private fun getTokoImage(tokoId: String): Int {
        return when (tokoId) {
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
    }
}
