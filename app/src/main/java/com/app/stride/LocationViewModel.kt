package com.app.stride

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class LocationViewModel : ViewModel() {
    private val _location = mutableStateOf<LocationData?>(null)
    val location: State<LocationData?> = _location

    var strides by mutableStateOf(listOf<StrideDataClass>())
    var name by mutableStateOf("")
    var startTime by mutableStateOf("Start")
    var endTime by mutableStateOf("End")

    var startDate by mutableStateOf<Long?>(null)
    var endDate by mutableStateOf<Long?>(null)

    fun updateLocation (newLocation: LocationData) {
        _location.value = newLocation
    }

    fun addStride(address: String): Int {
        val id = (strides.maxOfOrNull { it.id } ?: 0) + 1
        strides += StrideDataClass(
            id,
            name.ifBlank { "No name" },
            startTime = startTime,
            endTime = endTime,
            startDate = startDate,
            endDate = endDate,
            address = address
        )
        name = ""
        startTime = "Start"
        endTime = "End"
        startDate = null
        endDate = null
        return id
    }

    fun fetchAddress (location: LocationData) {
        val id = addStride("Finding location...")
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

            strides = strides.map {
                if (it.id == id){ it.copy(address = address ?: "No location provided!") }
                else { it }
            }
        }
    }
}
