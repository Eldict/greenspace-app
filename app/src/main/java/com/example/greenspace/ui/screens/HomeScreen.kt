package com.example.greenspace.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.greenspace.ui.theme.greenSpaceTopBarColors
import com.example.greenspace.data.MyPlant
import com.example.greenspace.data.PlantType
import com.example.greenspace.navigation.Routes

// Home screen: top bar, an add button and the user's plants, thirsty ones first.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    myPlants: List<MyPlant>,
    plantTypes: List<PlantType>,
    onAddPlantClick: () -> Unit,
    onPlantClick: (plantId: Int) -> Unit,
    recentlyDeletedPlant: MyPlant?,
    onUndoDelete: () -> Unit,
    onDeleteMessageGone: () -> Unit,
    onTabClick: (route: String) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    // After a delete, show "Jerry deleted" with an Undo button at the bottom.
    LaunchedEffect(recentlyDeletedPlant) {
        if (recentlyDeletedPlant != null) {
            val result = snackbarHostState.showSnackbar(
                message = "${recentlyDeletedPlant.nickname} deleted",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                onUndoDelete()
            } else {
                onDeleteMessageGone()
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = { MainBottomBar(currentRoute = Routes.HOME, onTabClick = onTabClick) },
        topBar = {
            TopAppBar(
                title = { Text("GreenSpace") },
                colors = greenSpaceTopBarColors()
            )
        },
        floatingActionButton = {
            // A wide button with a plus and words, so it is clear what it does.
            ExtendedFloatingActionButton(
                onClick = onAddPlantClick,
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ) {
                Text(text = "+  Add plant", style = MaterialTheme.typography.titleMedium)
            }
        }
    ) { innerPadding ->
        if (myPlants.isEmpty()) {
            EmptyHome(modifier = Modifier.padding(innerPadding))
        } else {
            // Split the plants: water today or overdue first, the rest after.
            val needsWater = myPlants.filter { myPlant ->
                val plantType = plantTypes.find { it.id == myPlant.plantTypeId }
                plantType != null &&
                    daysUntilWatering(myPlant.lastWateredDate, plantType.waterEveryDays) <= 0
            }
            val otherPlants = myPlants.filter { it !in needsWater }

            // Two cards per row. Headings take the full width of the grid.
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                // Extra space at the bottom (88dp) so the last cards can scroll clear of the Add plant button.
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (needsWater.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SectionHeading(title = "Needs water today", subtitle = null)
                    }
                    items(needsWater, key = { it.id }) { myPlant ->
                        PlantCard(
                            myPlant = myPlant,
                            plantType = plantTypes.find { it.id == myPlant.plantTypeId },
                            onClick = { onPlantClick(myPlant.id) }
                        )
                    }
                }
                if (otherPlants.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        if (needsWater.isEmpty()) {
                            SectionHeading(title = "No plants need water today", subtitle = null)
                        } else {
                            SectionHeading(title = "Your other plants", subtitle = null)
                        }
                    }
                    items(otherPlants, key = { it.id }) { myPlant ->
                        PlantCard(
                            myPlant = myPlant,
                            plantType = plantTypes.find { it.id == myPlant.plantTypeId },
                            onClick = { onPlantClick(myPlant.id) }
                        )
                    }
                }
            }
        }
    }
}

// A heading above a group of cards, with an optional short line under it.
@Composable
fun SectionHeading(title: String, subtitle: String?) {
    Column(modifier = Modifier.padding(top = 4.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        if (subtitle != null) {
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

// Shown when there are no plants: a big plant block that waves, and a short message.
@Composable
fun EmptyHome(modifier: Modifier = Modifier) {
    // Rocks the block from -8 to 8 degrees and back, forever.
    val waveTransition = rememberInfiniteTransition(label = "wave")
    val waveAngle by waveTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waveAngle"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        PlantMoodBlock(
            letter = "Hi",
            mood = PlantMood.HAPPY,
            blockSize = 120.dp,
            modifier = Modifier.rotate(waveAngle)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Add your first plant",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Tap Add plant to start.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}
