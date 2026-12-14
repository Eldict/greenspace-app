package com.example.greenspace.navigation

// The names of the screens, used by the NavHost.
object Routes {
    const val HOME = "home"
    const val ADD_PLANT = "add_plant"
    const val LIGHT_CHECK = "light_check"
    const val SETTINGS = "settings"

    // Details needs the plant id in the route, for example "plant_details/3".
    const val PLANT_DETAILS = "plant_details/{plantId}"

    // Builds the real route for one plant.
    fun plantDetails(plantId: Int) = "plant_details/$plantId"

    // Light check for one plant, for example "plant_light/3".
    const val PLANT_LIGHT = "plant_light/{plantId}"

    // Builds the real light check route for one plant.
    fun plantLight(plantId: Int) = "plant_light/$plantId"
}