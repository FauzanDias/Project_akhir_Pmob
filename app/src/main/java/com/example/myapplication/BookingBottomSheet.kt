package com.example.myapplication

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class BookingBottomSheet : BottomSheetDialogFragment() {

    private lateinit var unitRepository: UnitRepository
    private var selectedUnit: UnitItem? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.bottomsheet_booking, container, false)

        val tokoId = arguments?.getString("tokoId") ?: ""
        val tokoNama = arguments?.getString("tokoNama") ?: ""
        val unitCollection = arguments?.getString("unitCollection") ?: "u1"

        val edtNama = view.findViewById<EditText>(R.id.edtNamaPenyewa)
        val rvUnits = view.findViewById<RecyclerView>(R.id.rvUnits)
        val tvSelected = view.findViewById<TextView>(R.id.tvSelected) // TextView untuk unit terpilih
        val edtTanggal = view.findViewById<EditText>(R.id.edtTanggal)
        val edtJamMulai = view.findViewById<EditText>(R.id.edtJamMulai)
        val edtJamSelesai = view.findViewById<EditText>(R.id.edtJamSelesai)
        val tvTotal = view.findViewById<TextView>(R.id.tvTotal)
        val btnBooking = view.findViewById<Button>(R.id.btnBooking)

        unitRepository = UnitRepository()
        rvUnits.layoutManager = LinearLayoutManager(requireContext())

        val imageRepo = ImageRepository(requireContext())

        unitRepository.fetchUnitsByToko(
            tokoId = tokoId,
            unitCollection = unitCollection,
            onSuccess = { units ->
                rvUnits.adapter = UnitAdapter(
                    units = units,
                    imageRepository = imageRepo
                ) { unit ->
                    selectedUnit = unit
                    tvSelected.text = "Unit terpilih: ${unit.nama}"
                    tvSelected.setTypeface(null, android.graphics.Typeface.BOLD)
                }
            },
            onError = { it.printStackTrace() }
        )


        edtTanggal.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                requireActivity(),
                { _, y, m, d ->
                    edtTanggal.setText(String.format("%04d-%02d-%02d", y, m + 1, d))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        fun pickTime(editText: EditText) {
            val cal = Calendar.getInstance()
            TimePickerDialog(
                requireActivity(),
                { _, h, m ->
                    editText.setText(String.format("%02d:%02d", h, m))
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                true
            ).show()
        }

        edtJamMulai.setOnClickListener { pickTime(edtJamMulai) }
        edtJamSelesai.setOnClickListener { pickTime(edtJamSelesai) }

        btnBooking.setOnClickListener {

            val unit = selectedUnit ?: run {
                Toast.makeText(context, "Pilih unit", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val nama = edtNama.text.toString().trim()
            val tanggal = edtTanggal.text.toString()
            val jamMulai = edtJamMulai.text.toString()
            val jamSelesai = edtJamSelesai.text.toString()

            if (nama.isEmpty() || tanggal.isEmpty() || jamMulai.isEmpty() || jamSelesai.isEmpty()) {
                Toast.makeText(context, "Lengkapi semua data", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val durasiJam = hitungDurasiJam(jamMulai, jamSelesai)
            if (durasiJam <= 0) {
                Toast.makeText(context, "Jam tidak valid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val total = unit.harga * durasiJam
            tvTotal.text = "Total: Rp $total"

            saveBookingWithStockUpdate(
                tokoId, tokoNama, unitCollection, unit,
                nama, tanggal, jamMulai, jamSelesai,
                durasiJam, total
            )
        }

        return view
    }

    private fun hitungDurasiJam(start: String, end: String): Int {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        val s = sdf.parse(start) ?: return 0
        val e = sdf.parse(end) ?: return 0
        val diff = (e.time - s.time) / (1000 * 60 * 60)
        return if (diff > 0) diff.toInt() else 0
    }

    private fun saveBookingWithStockUpdate(
        tokoId: String,
        tokoNama: String,
        unitCollection: String,
        unit: UnitItem,
        nama: String,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        durasi: Int,
        total: Long
    ) {
        val db = FirebaseFirestore.getInstance()

        val unitRef = db
            .collection("dyto")
            .document(tokoId)
            .collection(unitCollection) // 🔥 DINAMIS
            .document(unit.id)

        val bookingRef = db.collection("bookings").document()

        db.runTransaction { transaction ->
            val snapshot = transaction.get(unitRef)
            val currentStock = snapshot.getLong("stok") ?: 0L

            if (currentStock <= 0) throw Exception("STOK_HABIS")

            transaction.update(unitRef, "stok", currentStock - 1)

            val booking = hashMapOf(
                "tokoId" to tokoId,
                "tokoNama" to tokoNama,
                "unitId" to unit.id,
                "unitNama" to unit.nama,
                "namaPenyewa" to nama,
                "tanggal" to tanggal,
                "jamMulai" to jamMulai,
                "jamSelesai" to jamSelesai,
                "durasiJam" to durasi,
                "totalHarga" to total,
                "status" to "pending",
                "createdAt" to System.currentTimeMillis()
            )

            transaction.set(bookingRef, booking)
            null
        }.addOnSuccessListener {
            if (isAdded) {
                Toast.makeText(context, "Booking berhasil", Toast.LENGTH_SHORT).show()
                dismiss()
            }
        }.addOnFailureListener {
            if (isAdded) {
                Toast.makeText(context, "Stok habis / gagal booking", Toast.LENGTH_LONG).show()
            }
        }
    }
}
