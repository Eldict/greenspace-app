package com.example.greenspace.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.greenspace.data.MyPlant
import com.example.greenspace.ui.screens.AddPlantScreen
import com.example.greenspace.ui.screens.HomeScreen
import com.example.greenspace.viewmodel.PlantViewModel
import java.time.LocalDate

// Connects the screens. Starts on Home.
@Composable
fun AppNavigation(plantViewModel: PlantViewModel) {
    val navController = rememberNavController()
    val myPlants by plantViewModel.myPlants.collectAsState()
    val plantTypes by plantViewModel.plantTypes.collectAsState()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                myPlants = myPlants,
                plantTypes = plantTypes,
                onAddPlantClick = { navController.navigate(Routes.ADD_PLANT) }
            )
        }
        composable(Routes.ADD_PLANT) {
            AddPlantScreen(
                plantTypes = plantTypes,
                onSave = { nickname, plantTypeId ->
                    // New plants count as watered today. The photo comes later.
                    plantViewModel.addPlant(
                        MyPlant(
                            nickname = nickname,
                            photoUri = null,
                            lastWateredDate = LocalDate.now().toString(),
                            plantTypeId = plantTypeId
                        )
                    )
                    // Go back to Home.
                    navController.popBackStack()
                }
            )
        }
    }
}