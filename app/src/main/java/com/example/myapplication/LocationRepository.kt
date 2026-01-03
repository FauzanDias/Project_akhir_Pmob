package com.example.myapplication

import com.google.firebase.firestore.FirebaseFirestore

class LocationRepository {

    private val db = FirebaseFirestore.getInstance()

    fun fetchLocations(
        onSuccess: (List<LocationItem>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.collection("dyto")
            .get()
            .addOnSuccessListener { result ->
                val locations = result.documents.mapNotNull { doc ->
                    try {
                        LocationItem(
                            id = doc.id,
                            nama = doc.getString("nama") ?: "",
                            lokasi = doc.getString("lokasi") ?: "",
                            lat = doc.getDouble("lat") ?: 0.0,
                            lng = doc.getDouble("lng") ?: 0.0,
                            logoRes = R.mipmap.ic_launcher, // sementara lokal
                            unit = doc.get("unit") as? List<String> ?: emptyList(),
                            jam = doc.getString("jam") ?: ""
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
                onSuccess(locations)
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }
}
