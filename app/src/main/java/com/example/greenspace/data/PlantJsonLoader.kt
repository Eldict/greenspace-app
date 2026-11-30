package com.example.greenspace.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Reads the built-in plant list from assets/plants.json.

// Matches the top level of the JSON file: an object holding the list "plants".
@Serializable
data class PlantListFile(val plants: List<PlantType>)

// Opens plants.json, reads its text and converts it into PlantType objects.
fun loadPlantTypesFromJson(context: Context): List<PlantType> {
    val jsonText = context.assets.open("plants.json").bufferedReader().use { it.readText() }
    return Json.decodeFromString<PlantListFile>(jsonText).plants
}