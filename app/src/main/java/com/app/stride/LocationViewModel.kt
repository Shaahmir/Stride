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
    var address by mutableStateOf("")
    var startTime by mutableStateOf("Start")
    var endTime by mutableStateOf("End")

    var startDate by mutableStateOf<Long?>(null)
    var endDate by mutableStateOf<Long?>(null)

    var pickedLocation by mutableStateOf<LocationData?>(null)

    fun updateLocation (newLocation: LocationData) {
        _location.value = newLocation
    }

    fun addStride(): Int {

        val id = (strides.maxOfOrNull { it.id } ?: 0) + 1

        strides += StrideDataClass(
            id,
            name.ifBlank { "No name" },
            startTime = startTime,
            endTime = endTime,
            startDate = startDate,
            endDate = endDate,
            address = address,
            latitude = pickedLocation?.latitude,
            longitude = pickedLocation?.longitude
        )

        name = ""
        startTime = "Start"
        endTime = "End"
        startDate = null
        endDate = null
        address = ""
        pickedLocation = null

        return id
    }

    fun fetchAddress (location: LocationData, locationUtils: LocationUtils) {
        address = "Finding location..."
        pickedLocation = location
        viewModelScope.launch () {
            locationUtils.reverseGeocoding (location) { result ->
                address = result
            }
        }
    }
}
