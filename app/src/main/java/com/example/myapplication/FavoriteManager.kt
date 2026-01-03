package com.example.myapplication

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class FavoriteManager(context: Context) {

    private val prefs = context.getSharedPreferences("favorites_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val KEY_FAVORITES = "favorite_locations"

    fun getFavorites(): List<LocationItem> {
        val json = prefs.getString(KEY_FAVORITES, null) ?: return emptyList()
        val type = object : TypeToken<List<LocationItem>>() {}.type
        return gson.fromJson(json, type)
    }

    fun addFavorite(item: LocationItem) {
        val current = getFavorites().toMutableList()
        if (current.none { it.id == item.id }) {
            current.add(item)
            save(current)
        }
    }

    fun removeFavorite(id: String) {
        val current = getFavorites().filter { it.id != id }
        save(current)
    }

    fun isFavorite(id: String): Boolean {
        return getFavorites().any { it.id == id }
    }

    private fun save(list: List<LocationItem>) {
        val json = gson.toJson(list)
        prefs.edit().putString(KEY_FAVORITES, json).apply()
    }
}
