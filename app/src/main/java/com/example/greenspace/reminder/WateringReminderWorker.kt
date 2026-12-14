package com.example.greenspace.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.greenspace.data.PlantDatabase
import com.example.greenspace.data.PlantRepository
import com.example.greenspace.ui.screens.daysUntilWatering

// The job WorkManager runs once a day, even when the app is closed.
// It finds the plants that need water today and shows one notification for them.
class WateringReminderWorker(
    context: Context,
    workerParameters: WorkerParameters
) : CoroutineWorker(context, workerParameters) {

    override suspend fun doWork(): Result {
        val repository = PlantRepository(PlantDatabase.build(applicationContext).plantDao())
        val myPlants = repository.getMyPlantsOnce()
        val plantTypes = repository.getPlantTypesOnce()

        // Plants with 0 days or fewer left (water today or overdue).
        val thirstyPlantNames = myPlants.filter { myPlant ->
            val plantType = plantTypes.find { it.id == myPlant.plantTypeId }
            plantType != null &&
                daysUntilWatering(myPlant.lastWateredDate, plantType.waterEveryDays) <= 0
        }.map { it.nickname }

        // The test button always shows a message. The daily job only shows one when a plant is thirsty.
        val isTest = inputData.getBoolean(KEY_IS_TEST, false)
        if (thirstyPlantNames.isNotEmpty() || isTest) {
            val title = if (thirstyPlantNames.isEmpty()) "All good" else "Time to water"
            showWateringNotification(applicationContext, title, reminderMessage(thirstyPlantNames))
        }
        return Result.success()
    }

    companion object {
        const val KEY_IS_TEST = "isTest"
    }
}
