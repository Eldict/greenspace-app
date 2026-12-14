package com.example.greenspace.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.greenspace.ui.theme.greenSpaceTopBarColors
import com.example.greenspace.data.MyPlant
import com.example.greenspace.data.PlantType
import com.example.greenspace.navigation.Routes
import com.example.greenspace.ui.theme.DryLeaf
import com.example.greenspace.ui.theme.PaleLeaf
import com.example.greenspace.ui.theme.PaleSun
import com.example.greenspace.ui.theme.SoilBrown
import com.example.greenspace.ui.theme.SproutGreen

// The least light (in lux) each light need from plants.json is happy with.
fun minimumLuxFor(lightNeed: String): Float {
    return when (lightNeed) {
        "Low" -> 500f
        "Medium" -> 2500f
        "High" -> 10000f
        else -> 2500f
    }
}

// Turns a lux reading into words, so the level is not shown by colour alone.
fun lightLevelName(lux: Float): String {
    return when {
        lux < 500f -> "Too dark for most plants"
        lux < 2500f -> "Low light"
        lux < 10000f -> "Medium light"
        else -> "Bright light"
    }
}

// Light Check screen: reads the phone's light sensor and says which plants would like this spot.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LightCheckScreen(
    myPlants: List<MyPlant>,
    plantTypes: List<PlantType>,
    onTabClick: (route: String) -> Unit
) {
    val context = LocalContext.current
    // The latest reading in lux. Null until the first reading arrives.
    var lightValue by remember { mutableStateOf<Float?>(null) }
    // Some phones have no light sensor, so check before using it.
    val hasLightSensor = remember {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) != null
    }

    // Listen to the sensor only while this screen is open (Lecture 6 pattern).
    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        val lightSensorListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event != null) {
                    lightValue = event.values[0]
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (lightSensor != null) {
            sensorManager.registerListener(
                lightSensorListener,
                lightSensor,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
        onDispose {
            // Stop listening when the screen closes, to save battery.
            sensorManager.unregisterListener(lightSensorListener)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Light check") },
                colors = greenSpaceTopBarColors()
            )
        },
        bottomBar = {
            MainBottomBar(currentRoute = Routes.LIGHT_CHECK, onTabClick = onTabClick)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Put the phone where the plant stands, screen facing up.",
                style = MaterialTheme.typography.bodyLarge
            )

            val currentLux = lightValue
            if (!hasLightSensor) {
                Text(
                    text = "This phone has no light sensor, so the light check cannot work here.",
                    style = MaterialTheme.typography.bodyLarge
                )
            } else if (currentLux == null) {
                Text(text = "Reading the light...", style = MaterialTheme.typography.bodyLarge)
            } else {
                LightReadingCard(lux = currentLux)

                if (myPlants.isNotEmpty()) {
                    Text(text = "Your plants here", style = MaterialTheme.typography.titleLarge)
                    myPlants.forEach { myPlant ->
                        val plantType = plantTypes.find { it.id == myPlant.plantTypeId }
                        if (plantType != null) {
                            PlantLightVerdict(myPlant = myPlant, plantType = plantType, lux = currentLux)
                        }
                    }
                }
            }
        }
    }
}

// The big reading: the level in words and the number of lux. The colour fades as the light changes.
@Composable
fun LightReadingCard(lux: Float) {
    val cardColor by animateColorAsState(
        targetValue = when {
            lux < 500f -> DryLeaf
            lux < 2500f -> PaleSun
            lux < 10000f -> PaleLeaf
            else -> SproutGreen
        },
        animationSpec = tween(durationMillis = 400),
        label = "lightCardColor"
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardColor,
            // The card colours are always light, so the text is always dark.
            contentColor = SoilBrown
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = lightLevelName(lux),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${lux.toInt()} lux",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// One line per plant: is this spot bright enough for it?
@Composable
fun PlantLightVerdict(myPlant: MyPlant, plantType: PlantType, lux: Float) {
    val isBrightEnough = lux >= minimumLuxFor(plantType.lightNeed)
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = myPlant.nickname, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Likes: ${lightMessage(plantType.lightNeed)}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Text(
            text = if (isBrightEnough) "Good spot" else "Too dark here",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            // Green for a good spot, the theme's error colour for too dark. The words say it too.
            color = if (isBrightEnough) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.error
        )
    }
}
