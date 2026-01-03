package com.example.myapplication

data class BookingItem(
    val id: String = "",
    val tokoNama: String = "",
    val unitNama: String = "",
    val namaPenyewa: String = "",
    val tanggal: String = "",
    val jamMulai: String = "",
    val jamSelesai: String = "",
    val totalHarga: Long = 0,
    val status: String = ""
)
