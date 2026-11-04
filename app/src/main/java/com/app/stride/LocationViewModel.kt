package com.app.stride

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class LocationViewModel : ViewModel() {
    private val _location = mutableStateOf<LocationData?>(null)
    val location: State<LocationData?> = _location

    var items by mutableStateOf(listOf<ItemDataClass>())
    var itemName by mutableStateOf("")
    var itemQuantity by mutableStateOf("1")

    fun updateLocation (newLocation: LocationData) {
        _location.value = newLocation
    }

    fun addItem(address: String): Int {
        val id = (items.maxOfOrNull { it.id } ?: 0) + 1
        items += ItemDataClass(
            id,
            itemName.ifBlank { "Item" },
            itemQuantity.toIntOrNull() ?: 1,
            address = address
        )
        itemName = ""
        itemQuantity = "1"
        return id
    }

    fun fetchAddress (location: LocationData) {
        val id = addItem("Finding address...")
        viewModelScope.launch {
            val address = try {
                RetroFitClient.create()
                    .getAddress(
                        "${location.latitude},${location.longitude}",
                        BuildConfig.GOOGLE_MAPS_API_KEY
                    )
                    .results.firstOrNull()?.formatted_address
            } catch (e: Exception) {
                Log.d("Geocoding", "${e.cause} ${e.message}")
                null
            }

            items = items.map {
                if (it.id == id){ it.copy(address = address ?: "No location provided!") }
                else { it }
            }
        }
    }
}
