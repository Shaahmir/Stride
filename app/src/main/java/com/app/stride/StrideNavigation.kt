package com.app.stride

import androidx.compose.runtime.Composable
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

            val location = viewModel.location.value ?: LocationData(0.0, 0.0)

            LocationScreen(location =  location, onSelect = {selected ->
                viewModel.fetchAddress(selected)
                navController.popBackStack()
            })
        }
    }
}
