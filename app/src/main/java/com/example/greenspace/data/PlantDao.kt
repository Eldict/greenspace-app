package com.example.greenspace.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// The questions and actions the app can use on the database.
@Dao
interface PlantDao {

    // All plant types, for the "pick your plant" pictures.
    @Query("SELECT * FROM plant_type")
    fun getAllPlantTypes(): Flow<List<PlantType>>

    // How many plant types exist, used to fill the list only once.
    @Query("SELECT COUNT(*) FROM plant_type")
    suspend fun countPlantTypes(): Int

    // Adds many plant types at once.
    @Insert
    suspend fun insertPlantTypes(plantTypes: List<PlantType>)

    // All of the user's plants. Flow updates the Home screen by itself.
    @Query("SELECT * FROM my_plant")
    fun getAllMyPlants(): Flow<List<MyPlant>>

    // All of the user's plants once, without live updates. Used by the daily reminder.
    @Query("SELECT * FROM my_plant")
    suspend fun getMyPlantsOnce(): List<MyPlant>

    // All plant types once, without live updates. Used by the daily reminder.
    @Query("SELECT * FROM plant_type")
    suspend fun getPlantTypesOnce(): List<PlantType>

    // One plant by its id, for the details screen.
    @Query("SELECT * FROM my_plant WHERE id = :plantId")
    suspend fun getMyPlant(plantId: Int): MyPlant?

    // Adds one plant the user owns.
    @Insert
    suspend fun insertMyPlant(myPlant: MyPlant)

    // Saves where the plant's photo is stored.
    @Query("UPDATE my_plant SET photoUri = :photoUri WHERE id = :plantId")
    suspend fun updatePhotoUri(plantId: Int, photoUri: String)

    // Removes one plant the user owns.
    @Delete
    suspend fun deleteMyPlant(myPlant: MyPlant)

    // Saves a new "last watered" date for one plant.
    @Query("UPDATE my_plant SET lastWateredDate = :newDate WHERE id = :plantId")
    suspend fun updateLastWateredDate(plantId: Int, newDate: String)

    // Saves a light reading (lux and date) for one plant. Other plants keep their own reading.
    @Query("UPDATE my_plant SET lastLightLux = :lux, lastLightDate = :date WHERE id = :plantId")
    suspend fun updateLightReading(plantId: Int, lux: Int, date: String)
}