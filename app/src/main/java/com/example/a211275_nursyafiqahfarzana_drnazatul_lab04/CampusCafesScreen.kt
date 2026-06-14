package com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data.OrderUiState
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data.FoodItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusCafesScreen(
    uiState: OrderUiState,
    catalogItems: List<FoodItem>, // Fed directly from viewModel.allCatalogItems state stream
    onTriggerSensorScan: () -> Unit, // Binds to viewModel.refreshUserCoordinates()
    onFetchNutrition: (FoodItem) -> Unit, // Binds to viewModel.fetchIngredientsForLocalFood()
    onClaimFood: (FoodItem) -> Unit, // Binds to viewModel.addToCart()
    onBack: () -> Unit
) {
    // Tracks which card ID is currently expanded to display Edamam nutrition values
    var expandedItemId by remember { mutableStateOf<Int?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.any { it }) { onTriggerSensorScan() }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Campus Surplus Marketplace") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {

            // PILLAR 4 Display: Current Active GPS Location Coordinates
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "📍 Student Hardware GPS Center",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Latitude: ${uiState.currentLatitude} | Longitude: ${uiState.currentLongitude}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(onClick = { onTriggerSensorScan() }, modifier = Modifier.fillMaxWidth()) {
                Text("Update Location & Sort Nearest Cafes First")
            }

            Spacer(modifier = Modifier.height(15.dp))

            if (catalogItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No surplus bundles available nearby right now.", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                LazyColumn {
                    items(catalogItems) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            onClick = {
                                // Toggle expansion window and fetch live internet records on execution
                                if (expandedItemId == item.id) {
                                    expandedItemId = null
                                } else {
                                    expandedItemId = item.id
                                    onFetchNutrition(item)
                                }
                            }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = item.name, style = MaterialTheme.typography.titleMedium)
                                        Text(text = "Vendor: ${item.vendor}", style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Text(
                                        text = "RM ${String.format("%.2f", item.price)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                // PILLAR 3 Presentation Segment: Dynamic Animated Expansion Window showing Edamam Network API Content
                                AnimatedVisibility(visible = expandedItemId == item.id) {
                                    Column(modifier = Modifier.padding(top = 12.dp)) {
                                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                        Text(
                                            text = "🥗 Live Edamam Nutritional Profile:",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                        Text(
                                            text = item.ingredients, // Holds values passed into local database from Web API
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(
                                            onClick = { onClaimFood(item) },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Reserve & Add to Cart")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}