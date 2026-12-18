package com.app.stride

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun LocationScreen (location: LocationData, onSelect: (LocationData) -> Unit) {

    val userLocation = remember {
        mutableStateOf(LatLng(location.latitude, location.longitude))
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(userLocation.value, 10f)
    }

    Box (modifier = Modifier.fillMaxSize()) {
        GoogleMap (
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            contentPadding = PaddingValues(start = 10.dp, bottom = 25.dp),
            onMapClick = {userLocation.value = it},
            uiSettings = MapUiSettings(zoomControlsEnabled = false)
        ){
            Marker(state = remember (userLocation.value) {
                MarkerState(position = userLocation.value)
            })
        }

        Button (
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 20.dp),
            onClick = {
                onSelect(LocationData(userLocation.value.latitude, userLocation.value.longitude))
            }
        ){
            Text ("Select Location")
        }
    }
}
