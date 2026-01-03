package com.example.myapplication

import com.google.firebase.firestore.FirebaseFirestore

class UnitRepository {

    private val db = FirebaseFirestore.getInstance()

    fun fetchUnitsByToko(
        tokoId: String,
        unitCollection: String, // 👈 DINAMIS (u1, u2, dll)
        onSuccess: (List<UnitItem>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.collection("dyto")
            .document(tokoId)
            .collection(unitCollection)
            .get()
            .addOnSuccessListener { result ->
                val units = result.documents.mapNotNull { doc ->
                    try {
                        UnitItem(
                            id = doc.id,
                            nama = doc.getString("nama") ?: "",
                            jenis = doc.getString("jenis") ?: "",
                            harga = doc.getLong("harga") ?: 0L,
                            stok = (doc.getLong("stok") ?: 0L).toInt(),
                            tersedia = doc.getBoolean("tersedia") ?: true,
                            imageKey = doc.getString("imageKey") ?: ""
                        )

                    } catch (e: Exception) {
                        null
                    }
                }
                onSuccess(units)
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }
}
