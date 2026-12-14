package com.example.greenspace.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.greenspace.ui.theme.greenSpaceTopBarColors
import coil.compose.AsyncImage
import com.example.greenspace.R
import com.example.greenspace.data.PlantType

// Add Plant screen: type a nickname, pick a plant type, save.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlantScreen(
    plantTypes: List<PlantType>,
    onSave: (nickname: String, plantTypeId: Int) -> Unit,
    onBackClick: () -> Unit
) {
    var nickname by remember { mutableStateOf("") }
    var selectedTypeId by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add plant") },
                // Back to Home without saving.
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it },
                label = { Text("Nickname") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Plant type",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )

            // Takes the remaining height so the Save button stays visible.
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(plantTypes, key = { it.id }) { plantType ->
                    val isSelected = plantType.id == selectedTypeId
                    // At least 48dp tall so it is easy to tap. The chosen row gets a pale green background.
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else Color.Transparent
                            )
                            .clickable { selectedTypeId = plantType.id }
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Small picture of the plant type from the assets folder, so it can be found by its look.
                        // No contentDescription: the name next to it is read out already.
                        AsyncImage(
                            model = "file:///android_asset/plant_pictures/${plantType.imageName}.jpg",
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        // A tick as well as bold text, so it is not shown by style alone.
                        Text(
                            text = if (isSelected) "✓ ${plantType.name}" else plantType.name,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                }
            }

            SquishyButton(
                onClick = { onSave(nickname.trim(), selectedTypeId!!) },
                // Save only works when a nickname and a type are chosen.
                enabled = nickname.isNotBlank() && selectedTypeId != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text("Save")
            }
        }
    }
}