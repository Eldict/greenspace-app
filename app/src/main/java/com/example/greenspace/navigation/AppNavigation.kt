package com.example.greenspace.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.greenspace.data.MyPlant
import com.example.greenspace.ui.screens.AddPlantScreen
import com.example.greenspace.ui.screens.HomeScreen
import com.example.greenspace.ui.screens.LightCheckScreen
import com.example.greenspace.ui.screens.SettingsScreen
import com.example.greenspace.ui.screens.PlantDetailsScreen
import com.example.greenspace.ui.screens.PlantLightScreen
import com.example.greenspace.viewmodel.PlantViewModel
import com.example.greenspace.viewmodel.SettingsViewModel
import java.time.LocalDate

// Connects the screens. Starts on Home.
@Composable
fun AppNavigation(plantViewModel: PlantViewModel, settingsViewModel: SettingsViewModel) {
    val navController = rememberNavController()
    val myPlants by plantViewModel.myPlants.collectAsState()
    val plantTypes by plantViewModel.plantTypes.collectAsState()
    val recentlyDeletedPlant by plantViewModel.recentlyDeletedPlant.collectAsState()
    val reminderState by settingsViewModel.reminderState.collectAsState()

    // Every screen change fades and grows in gently (300 ms), instead of sliding.
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = { fadeIn(tween(300)) + scaleIn(tween(300), initialScale = 0.95f) },
        exitTransition = { fadeOut(tween(300)) },
        popEnterTransition = { fadeIn(tween(300)) },
        popExitTransition = { fadeOut(tween(300)) + scaleOut(tween(300), targetScale = 0.95f) }
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                myPlants = myPlants,
                plantTypes = plantTypes,
                onAddPlantClick = { navController.navigate(Routes.ADD_PLANT) },
                onPlantClick = { plantId -> navController.navigate(Routes.plantDetails(plantId)) },
                recentlyDeletedPlant = recentlyDeletedPlant,
                onUndoDelete = { plantViewModel.undoDelete() },
                onDeleteMessageGone = { plantViewModel.clearRecentlyDeleted() },
                onTabClick = { route -> openTab(navController, route) }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                reminderState = reminderState,
                onReminderOnChange = { isOn -> settingsViewModel.setReminderOn(isOn) },
                onReminderTimeChange = { hour, minute -> settingsViewModel.setReminderTime(hour, minute) },
                onTestReminderClick = { settingsViewModel.sendTestReminder() },
                onTabClick = { route -> openTab(navController, route) }
            )
        }
        composable(Routes.LIGHT_CHECK) {
            LightCheckScreen(
                myPlants = myPlants,
                plantTypes = plantTypes,
                onPlantClick = { plantId -> navController.navigate(Routes.plantLight(plantId)) },
                onTabClick = { route -> openTab(navController, route) }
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
                },
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.PLANT_DETAILS,
            arguments = listOf(navArgument("plantId") { type = NavType.IntType })
        ) { backStackEntry ->
            // Read the plant id from the route, then find that plant in the live list.
            val plantId = backStackEntry.arguments?.getInt("plantId")
            val myPlant = myPlants.find { it.id == plantId }
            val plantType = plantTypes.find { it.id == myPlant?.plantTypeId }
            PlantDetailsScreen(
                myPlant = myPlant,
                plantType = plantType,
                onWateredClick = {
                    if (myPlant != null) {
                        plantViewModel.markWatered(myPlant.id, LocalDate.now().toString())
                    }
                },
                onPhotoTaken = { photoUri ->
                    if (myPlant != null) {
                        plantViewModel.updatePhoto(myPlant.id, photoUri)
                    }
                },
                onDeleteClick = {
                    if (myPlant != null) {
                        plantViewModel.deletePlant(myPlant)
                        // Back to Home, where the Undo message shows.
                        navController.popBackStack()
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.PLANT_LIGHT,
            arguments = listOf(navArgument("plantId") { type = NavType.IntType })
        ) { backStackEntry ->
            // Same idea as details: read the id from the route and find the plant.
            val plantId = backStackEntry.arguments?.getInt("plantId")
            val myPlant = myPlants.find { it.id == plantId }
            val plantType = plantTypes.find { it.id == myPlant?.plantTypeId }
            PlantLightScreen(
                myPlant = myPlant,
                plantType = plantType,
                onSaveReading = { lux ->
                    if (myPlant != null) {
                        plantViewModel.saveLightReading(myPlant.id, lux)
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
// Opens a bottom bar tab. Going back from any tab returns to Home, and tapping the
// same tab twice does not stack a second copy of the screen.
fun openTab(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(Routes.HOME)
        launchSingleTop = true
    }
}
