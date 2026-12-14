package com.example.greenspace.data

import kotlinx.coroutines.flow.Flow

// Middle layer between the screens and the DAO. Screens never call the DAO directly.
class PlantRepository(private val plantDao: PlantDao) {

    // The user's plants. Flow sends a new list whenever the table changes.
    val allMyPlants: Flow<List<MyPlant>> = plantDao.getAllMyPlants()

    // The 50 built-in plant types. Flow sends the list as soon as it is in the database.
    val allPlantTypes: Flow<List<PlantType>> = plantDao.getAllPlantTypes()

    // The functions below are suspend functions, so they run in the background and do not freeze the screen.
    suspend fun getMyPlant(plantId: Int) = plantDao.getMyPlant(plantId)

    suspend fun getMyPlantsOnce() = plantDao.getMyPlantsOnce()

    suspend fun getPlantTypesOnce() = plantDao.getPlantTypesOnce()

    suspend fun addMyPlant(myPlant: MyPlant) = plantDao.insertMyPlant(myPlant)

    suspend fun updatePhotoUri(plantId: Int, photoUri: String) =
        plantDao.updatePhotoUri(plantId, photoUri)

    suspend fun deleteMyPlant(myPlant: MyPlant) = plantDao.deleteMyPlant(myPlant)

    suspend fun updateLastWateredDate(plantId: Int, newDate: String) =
        plantDao.updateLastWateredDate(plantId, newDate)

    suspend fun updateLightReading(plantId: Int, lux: Int, date: String) =
        plantDao.updateLightReading(plantId, lux, date)
}