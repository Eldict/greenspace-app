package com.example.greenspace.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// The main Room database. Lists the tables and gives out the DAO.
@Database(
    entities = [PlantType::class, MyPlant::class],
    version = 2,
    exportSchema = false
)
abstract class PlantDatabase : RoomDatabase() {

    // Room writes the code for this function.
    abstract fun plantDao(): PlantDao

    companion object {
        // Holds the one and only database, so it is built once.
        @Volatile
        private var instance: PlantDatabase? = null

        fun build(context: Context): PlantDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PlantDatabase::class.java,
                    "plant_database"
                )
                    // Version 2 added the light reading to MyPlant. Old data is deleted and the tables are made again.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(object : RoomDatabase.Callback() {
                        // Runs the first time the database is made.
                        override fun onCreate(database: SupportSQLiteDatabase) {
                            super.onCreate(database)
                            fillPlantTypes(context)
                        }

                        // Runs after the old tables were deleted for a new version, so the plant types come back.
                        override fun onDestructiveMigration(database: SupportSQLiteDatabase) {
                            super.onDestructiveMigration(database)
                            fillPlantTypes(context)
                        }
                    })
                    .build()
                    .also { instance = it }
            }
        }

        // Reads the 50 plant types from plants.json and saves them, in the background.
        private fun fillPlantTypes(context: Context) {
            CoroutineScope(Dispatchers.IO).launch {
                instance?.plantDao()?.insertPlantTypes(loadPlantTypesFromJson(context))
            }
        }
    }
}