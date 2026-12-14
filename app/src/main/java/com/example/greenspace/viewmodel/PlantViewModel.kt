package com.example.greenspace.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.greenspace.data.MyPlant
import com.example.greenspace.data.PlantRepository
import com.example.greenspace.data.PlantType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

// Holds the data the screens show and passes actions to the repository.
class PlantViewModel(private val repository: PlantRepository) : ViewModel() {

    // The user's plants, as a StateFlow so Compose can show them.
    val myPlants: StateFlow<List<MyPlant>> = repository.allMyPlants
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // The built-in plant types, for the "pick your plant" pictures.
    val plantTypes: StateFlow<List<PlantType>> = repository.allPlantTypes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // The plant that was just deleted, kept so Undo can put it back. Null when there is none.
    private val _recentlyDeletedPlant = MutableStateFlow<MyPlant?>(null)
    val recentlyDeletedPlant: StateFlow<MyPlant?> = _recentlyDeletedPlant.asStateFlow()

    fun addPlant(myPlant: MyPlant) {
        viewModelScope.launch { repository.addMyPlant(myPlant) }
    }

    fun markWatered(plantId: Int, newDate: String) {
        viewModelScope.launch { repository.updateLastWateredDate(plantId, newDate) }
    }

    // Saves the location of a new photo for one plant.
    fun updatePhoto(plantId: Int, photoUri: String) {
        viewModelScope.launch { repository.updatePhotoUri(plantId, photoUri) }
    }

    // Saves the current light reading for one plant, with today's date.
    fun saveLightReading(plantId: Int, lux: Int) {
        val today = LocalDate.now().toString()
        viewModelScope.launch { repository.updateLightReading(plantId, lux, today) }
    }

    // Deletes the plant and remembers it for Undo.
    fun deletePlant(myPlant: MyPlant) {
        _recentlyDeletedPlant.value = myPlant
        viewModelScope.launch { repository.deleteMyPlant(myPlant) }
    }

    // Puts the last deleted plant back, with the same id and dates.
    fun undoDelete() {
        val deletedPlant = _recentlyDeletedPlant.value ?: return
        _recentlyDeletedPlant.value = null
        viewModelScope.launch { repository.addMyPlant(deletedPlant) }
    }

    // Forgets the deleted plant once the Undo message has gone.
    fun clearRecentlyDeleted() {
        _recentlyDeletedPlant.value = null
    }
}

// Builds the ViewModel, because it needs the repository passed in.
class PlantViewModelFactory(private val repository: PlantRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return PlantViewModel(repository) as T
    }
}