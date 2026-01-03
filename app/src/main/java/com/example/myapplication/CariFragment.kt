package com.example.myapplication

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.text.Editable
import android.text.TextWatcher

class CariFragment : Fragment() {

    private lateinit var rvLocations: RecyclerView
    private lateinit var edtSearch: EditText
    private lateinit var adapter: LocationAdapter

    private val repository = LocationRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_cari, container, false)

        rvLocations = view.findViewById(R.id.rvLocations)
        edtSearch = view.findViewById(R.id.edtSearch)

        rvLocations.layoutManager = LinearLayoutManager(requireContext())

        adapter = LocationAdapter(emptyList()) { selectedItem ->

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

        rvLocations.adapter = adapter

        loadDataFromFirestore()

        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                adapter.filter(s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        return view
    }

    private fun loadDataFromFirestore() {
        repository.fetchLocations(
            onSuccess = { locations ->
                adapter = LocationAdapter(locations) { selectedItem ->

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

                rvLocations.adapter = adapter
            },
            onError = {
                it.printStackTrace()
            }
        )
    }
}
