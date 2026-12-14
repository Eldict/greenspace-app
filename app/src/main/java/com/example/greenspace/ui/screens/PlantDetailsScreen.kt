package com.example.greenspace.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.greenspace.ui.theme.greenSpaceTopBarColors
import coil.compose.AsyncImage
import com.example.greenspace.data.MyPlant
import com.example.greenspace.data.createPlantPhotoUri
import com.example.greenspace.R
import com.example.greenspace.data.PlantType
import com.example.greenspace.ui.theme.WaterBlue
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.cos
import kotlin.math.sin

// Turns the light need from plants.json into a short friendly line.
fun lightMessage(lightNeed: String): String {
    return when (lightNeed) {
        "Low" -> "Shade is fine"
        "Medium" -> "Bright, indirect light"
        "High" -> "Lots of bright light"
        else -> lightNeed
    }
}

// Shows a date like 2026-12-13 as 13 December 2026.
fun friendlyDate(isoDate: String): String {
    return LocalDate.parse(isoDate).format(DateTimeFormatter.ofPattern("d MMMM yyyy"))
}

// Plant Details screen: the plant's mood, its care info and the "Watered today" button.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantDetailsScreen(
    myPlant: MyPlant?,
    plantType: PlantType?,
    onWateredClick: () -> Unit,
    onPhotoTaken: (photoUri: String) -> Unit,
    onDeleteClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(myPlant?.nickname ?: "Plant") },
                navigationIcon = {
                    // An arrow icon. contentDescription lets screen readers say "Back".
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = "Back"
                        )
                    }
                },
                colors = greenSpaceTopBarColors()
            )
        }
    ) { innerPadding ->
        // The plant can be missing for a moment while the list loads.
        if (myPlant == null || plantType == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Plant not found")
            }
        } else {
            PlantDetailsContent(
                myPlant = myPlant,
                plantType = plantType,
                onWateredClick = onWateredClick,
                onPhotoTaken = onPhotoTaken,
                onDeleteClick = onDeleteClick,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

// The body of the details screen, once the plant and its type are known.
@Composable
fun PlantDetailsContent(
    myPlant: MyPlant,
    plantType: PlantType,
    onWateredClick: () -> Unit,
    onPhotoTaken: (photoUri: String) -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val daysLeft = daysUntilWatering(myPlant.lastWateredDate, plantType.waterEveryDays)
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

    // Where the camera should save the next photo. rememberSaveable keeps it if the screen is rebuilt
    // while the camera app is open.
    var pendingPhotoUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    // Opens the phone's camera app. photoSaved is true when the user took a photo and pressed OK.
    val takePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { photoSaved ->
        val photoUri = pendingPhotoUri
        if (photoSaved && photoUri != null) {
            onPhotoTaken(photoUri.toString())
        }
    }

    // True for a short moment after "Watered today" is tapped. Starts the splash.
    var isSplashing by remember { mutableStateOf(false) }
    // Stays true after the first tap, so the "Watered" line stays on screen.
    var wateredJustNow by remember { mutableStateOf(false) }

    // Ends the splash after 600 ms.
    LaunchedEffect(isSplashing) {
        if (isSplashing) {
            delay(600)
            isSplashing = false
        }
    }

    // 0 to 1 while the drops fly out. Jumps straight back to 0 afterwards.
    val splashProgress by animateFloatAsState(
        targetValue = if (isSplashing) 1f else 0f,
        animationSpec = if (isSplashing) tween(durationMillis = 600) else snap(),
        label = "splashProgress"
    )
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Splash drops and the mood block, stacked on top of each other.
        Box(modifier = Modifier.size(220.dp), contentAlignment = Alignment.Center) {
            if (myPlant.photoUri != null) {
                // The user's own photo replaces the letter block. Coil loads it in the background.
                AsyncImage(
                    model = myPlant.photoUri,
                    contentDescription = "Photo of ${myPlant.nickname}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(24.dp))
                )
            } else {
                PlantMoodBlock(
                    letter = myPlant.nickname.take(1).uppercase(),
                    mood = plantMood(daysLeft),
                    blockSize = 130.dp,
                    bobs = false
                )
            }
            WaterSplash(progress = splashProgress)
        }

        Spacer(modifier = Modifier.height(16.dp))
        // The watering state in words, so it is never shown by colour alone.
        Text(
            text = wateringMessage(daysLeft),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )

        // A short confirmation after watering. Fades and grows in.
        AnimatedVisibility(
            visible = wateredJustNow,
            enter = fadeIn(tween(300)) + scaleIn(tween(300))
        ) {
            Text(
                text = "Watered. Next time in ${plantType.waterEveryDays} days.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DetailLine(label = "Plant type", value = plantType.name)
            DetailLine(label = "Water every", value = "${plantType.waterEveryDays} days")
            DetailLine(label = "Light", value = lightMessage(plantType.lightNeed))
            DetailLine(label = "Last watered", value = friendlyDate(myPlant.lastWateredDate))
        }

        Spacer(modifier = Modifier.height(32.dp))
        SquishyButton(
            onClick = {
                onWateredClick()
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                isSplashing = true
                wateredJustNow = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
        ) {
            Text(text = "Watered today", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = {
                val photoUri = createPlantPhotoUri(context)
                pendingPhotoUri = photoUri
                takePhotoLauncher.launch(photoUri)
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Text(text = if (myPlant.photoUri == null) "Take photo" else "Change photo")
        }

        Spacer(modifier = Modifier.height(12.dp))
        // Delete is quieter than the main button. Home shows an Undo message afterwards.
        OutlinedButton(
            onClick = onDeleteClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Text(text = "Delete plant", color = MaterialTheme.colorScheme.error)
        }
    }
}

// One line of care info, for example "Light: Shade is fine".
@Composable
fun DetailLine(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

// Six blue drops that fly out from the middle and fade, like a splash.
// progress goes from 0 (drops in the middle) to 1 (drops far out and invisible).
@Composable
fun WaterSplash(progress: Float) {
    if (progress == 0f) return
    val distance = 100f * progress
    for (dropNumber in 0 until 6) {
        val angle = Math.toRadians(dropNumber * 60.0)
        Box(
            modifier = Modifier
                .offset(
                    x = (cos(angle) * distance).dp,
                    y = (sin(angle) * distance).dp
                )
                .size(14.dp)
                .alpha(1f - progress)
                .clip(CircleShape)
                .background(WaterBlue)
        )
    }
}
