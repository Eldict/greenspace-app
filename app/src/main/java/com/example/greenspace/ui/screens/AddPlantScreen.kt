package com.example.greenspace.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.greenspace.data.PlantType

// Add Plant screen: type a nickname, pick a plant type, save.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlantScreen(
    plantTypes: List<PlantType>,
    onSave: (nickname: String, plantTypeId: Int) -> Unit
) {
    var nickname by remember { mutableStateOf("") }
    var selectedTypeId by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add plant") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedTypeId = plantType.id }
                            .padding(vertical = 12.dp)
                    ) {
                        // A tick as well as bold text, so it is not shown by style alone.
                        Text(
                            text = if (isSelected) "✓ ${plantType.name}" else plantType.name,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            Button(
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