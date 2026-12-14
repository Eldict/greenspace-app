package com.example.greenspace.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.greenspace.R
import com.example.greenspace.data.MyPlant
import com.example.greenspace.data.PlantType
import com.example.greenspace.ui.theme.greenSpaceTopBarColors

// Light check for one plant: the live reading from the light sensor, a Save button and the last saved reading.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantLightScreen(
    myPlant: MyPlant?,
    plantType: PlantType?,
    onSaveReading: (lux: Int) -> Unit,
    onBackClick: () -> Unit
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
            Text("Plant not found", modifier = Modifier.padding(innerPadding).padding(16.dp))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(text = plantType.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Likes: ${lightMessage(plantType.lightNeed)}",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Text(
                text = "Put the phone where ${myPlant.nickname} stands, screen facing up.",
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
                // Live: changes as the phone moves.
                LightReadingCard(lux = currentLux)
                LightVerdictText(
                    verdict = lightVerdict(currentLux, plantType.lightNeed),
                    style = MaterialTheme.typography.headlineSmall
                )
                SquishyButton(
                    onClick = { onSaveReading(currentLux.toInt()) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Save reading", style = MaterialTheme.typography.titleMedium)
                }
            }

            SavedLightReading(myPlant = myPlant, plantType = plantType)
        }
    }
}

// The reading saved last time, with its date, so it is clear how old it is.
@Composable
fun SavedLightReading(myPlant: MyPlant, plantType: PlantType) {
    val savedLux = myPlant.lastLightLux
    val savedDate = myPlant.lastLightDate
    Column {
        Text(text = "Saved reading", style = MaterialTheme.typography.titleMedium)
        if (savedLux == null || savedDate == null) {
            Text(text = "Not checked yet", style = MaterialTheme.typography.bodyLarge)
        } else {
            LightVerdictText(
                verdict = lightVerdict(savedLux.toFloat(), plantType.lightNeed),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "$savedLux lux on ${friendlyDate(savedDate)}",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
