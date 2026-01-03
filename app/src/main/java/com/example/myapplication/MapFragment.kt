package com.example.myapplication

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions

class MapFragment : Fragment(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private val repository = LocationRepository()

    private var locationList: List<LocationItem> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_map, container, false)

        val mapFragment = childFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment

        mapFragment.getMapAsync(this)

        return view
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        repository.fetchLocations(
            onSuccess = { locations ->
                locationList = locations
                mMap.clear()

                locations.forEach { item ->
                    val marker = mMap.addMarker(
                        MarkerOptions()
                            .position(LatLng(item.lat, item.lng))
                            .title(item.nama)
                            .snippet(item.lokasi)
                    )
                    marker?.tag = item.id
                }

                if (locations.isNotEmpty()) {
                    val first = locations.first()
                    mMap.moveCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(first.lat, first.lng),
                            12f
                        )
                    )
                }
            },
            onError = {
                it.printStackTrace()
            }
        )

        mMap.setOnMarkerClickListener { marker ->
            openDetailFromMarker(marker)
            true
        }
    }

    private fun openDetailFromMarker(marker: Marker) {
        val id = marker.tag as? String ?: return

        val selectedItem = locationList.find { it.id == id } ?: return

        val fragment = DetailTokoFragment().apply {
            arguments = Bundle().apply {
                putString("id", selectedItem.id)
                putString("nama", selectedItem.nama)
                putString("lokasi", selectedItem.lokasi)
                putDouble("lat", selectedItem.lat)
                putDouble("lng", selectedItem.lng)
                putInt("logo", selectedItem.logoRes)
                putStringArrayList("unit", ArrayList(selectedItem.unit))
                putString("jam", selectedItem.jam)
            }
        }

        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}
