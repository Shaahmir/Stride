package com.app.stride

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.compose.rememberNavController

@Composable
fun StrideNavigation (){

    val navController = rememberNavController()
    val viewModel: LocationViewModel = viewModel()
    val context = LocalContext.current
    val locationUtils = LocationUtils(context)

    NavHost (navController, startDestination = "StrideScreen"){

        composable ("StrideScreen"){
            Stride(
                locationUtils = locationUtils,
                viewModel = viewModel,
                navController = navController,
                context = context
            )
        }

        composable ("LocationScreen"){

            val location = viewModel.pickedLocation ?: viewModel.location.value

            if (location == null) {
                Box (
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ){
                    CircularProgressIndicator()
                }
            } else {
                LocationScreen(location =  location, onSelect = {selected ->
                    viewModel.fetchAddress(selected, locationUtils)
                    navController.popBackStack()
                })
            }
        }
    }
}
