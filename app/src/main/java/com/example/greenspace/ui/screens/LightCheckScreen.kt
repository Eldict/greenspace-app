package com.example.greenspace.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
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

// The most light (in lux) each light need is happy with. Above this, direct sun can burn the leaves.
// High light plants (like cacti and jade) have no top limit.
fun maximumLuxFor(lightNeed: String): Float {
    return when (lightNeed) {
        "Low" -> 10000f
        "Medium" -> 20000f
        else -> Float.MAX_VALUE
    }
}

// Turns a lux reading into words, so the level is not shown by colour alone.
fun lightLevelName(lux: Float): String {
    return when {
        lux < 500f -> "Too dark for most plants"
        lux < 2500f -> "Low light"
        lux < 10000f -> "Medium light"
        lux < 20000f -> "Bright light"
        else -> "Direct sun"
    }
}

// Says in words if a light reading suits a plant with this light need.
fun lightVerdict(lux: Float, lightNeed: String): String {
    return when {
        lux < minimumLuxFor(lightNeed) -> "Too dark here"
        lux > maximumLuxFor(lightNeed) -> "Too bright here"
        else -> "Good spot"
    }
}

// Light tab: a list of the user's plants. Tapping one opens its own light check.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LightCheckScreen(
    myPlants: List<MyPlant>,
    plantTypes: List<PlantType>,
    onPlantClick: (plantId: Int) -> Unit,
    onTabClick: (route: String) -> Unit
) {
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (myPlants.isEmpty()) {
                Text(
                    text = "Add a plant first, then check its light here.",
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                Text(
                    text = "Pick a plant to check the light where it stands.",
                    style = MaterialTheme.typography.bodyLarge
                )
                myPlants.forEach { myPlant ->
                    val plantType = plantTypes.find { it.id == myPlant.plantTypeId }
                    if (plantType != null) {
                        PlantLightRow(
                            myPlant = myPlant,
                            plantType = plantType,
                            onClick = { onPlantClick(myPlant.id) }
                        )
                    }
                }
            }
        }
    }
}

// One plant in the Light list: name, type and its saved result (or "Not checked yet").
@Composable
fun PlantLightRow(myPlant: MyPlant, plantType: PlantType, onClick: () -> Unit) {
    val savedLux = myPlant.lastLightLux
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = myPlant.nickname, style = MaterialTheme.typography.titleMedium)
                Text(text = plantType.name, style = MaterialTheme.typography.bodyMedium)
            }
            if (savedLux == null) {
                Text(
                    text = "Not checked yet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(horizontalAlignment = Alignment.End) {
                    LightVerdictText(
                        verdict = lightVerdict(savedLux.toFloat(), plantType.lightNeed),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(text = "$savedLux lux", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

// "Good spot" in green, "Too dark here" or "Too bright here" in the theme's error colour. The words say it too.
@Composable
fun LightVerdictText(verdict: String, style: TextStyle) {
    val isGood = verdict == "Good spot"
    Text(
        text = verdict,
        style = style,
        fontWeight = FontWeight.Medium,
        color = if (isGood) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.error
    )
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
