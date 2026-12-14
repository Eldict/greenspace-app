package com.example.greenspace.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.greenspace.ui.theme.DeepLeaf
import com.example.greenspace.ui.theme.DryLeaf
import com.example.greenspace.ui.theme.PaleSun
import com.example.greenspace.ui.theme.SoilBrown
import com.example.greenspace.ui.theme.SproutGreen

// How a plant feels, worked out from the days left until watering.
enum class PlantMood { HAPPY, DUE, OVERDUE }

// More than 1 day left is happy, today or tomorrow is due, past the day is overdue.
fun plantMood(daysLeft: Long): PlantMood {
    return when {
        daysLeft > 1 -> PlantMood.HAPPY
        daysLeft >= 0 -> PlantMood.DUE
        else -> PlantMood.OVERDUE
    }
}

// The plant picture block. Its colour, tilt and bounce follow the mood.
// The mood is also written as text next to it, so this is never the only sign.
@Composable
fun PlantMoodBlock(
    letter: String,
    mood: PlantMood,
    modifier: Modifier = Modifier,
    blockSize: Dp = 72.dp,
    bobs: Boolean = true
) {
    val blockColor by animateColorAsState(
        targetValue = when (mood) {
            PlantMood.HAPPY -> SproutGreen
            PlantMood.DUE -> PaleSun
            PlantMood.OVERDUE -> DryLeaf
        },
        animationSpec = tween(durationMillis = 400),
        label = "blockColor"
    )
    // Tilt in degrees: upright when happy, leaning more the thirstier it gets.
    val tilt by animateFloatAsState(
        targetValue = when (mood) {
            PlantMood.HAPPY -> 0f
            PlantMood.DUE -> -4f
            PlantMood.OVERDUE -> -12f
        },
        animationSpec = tween(durationMillis = 400),
        label = "tilt"
    )
    // How far the block sinks down (droops).
    val droop by animateDpAsState(
        targetValue = when (mood) {
            PlantMood.HAPPY -> 0.dp
            PlantMood.DUE -> 4.dp
            PlantMood.OVERDUE -> 10.dp
        },
        animationSpec = tween(durationMillis = 400),
        label = "droop"
    )
    // A small up and down bob that repeats forever, used only when happy and bobs is true.
    val bobTransition = rememberInfiniteTransition(label = "bob")
    val bobDistance by bobTransition.animateFloat(
        initialValue = 0f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bobOffset"
    )
    val bobOffset = if (mood == PlantMood.HAPPY && bobs) bobDistance.dp else 0.dp

    Box(
        modifier = modifier
            .offset(y = droop + bobOffset)
            .rotate(tilt)
            .size(blockSize)
            .clip(RoundedCornerShape(24.dp))
            .background(blockColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            style = MaterialTheme.typography.displaySmall,
            color = if (mood == PlantMood.HAPPY) DeepLeaf else SoilBrown
        )
    }
}
