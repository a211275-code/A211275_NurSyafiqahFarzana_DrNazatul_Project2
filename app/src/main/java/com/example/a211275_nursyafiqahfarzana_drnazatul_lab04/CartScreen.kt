package com.example.a211275_nursyafiqahfarzana_drnazatul_lab04

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data.FoodItem
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data.OrderUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    uiState: OrderUiState,
    cartItemsFromDb: List<FoodItem>, // Live data from Room stream
    onProceed: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            // FIXED: Standard CenterAlignedTopAppBar implementation
            CenterAlignedTopAppBar(
                title = { Text("My Cart", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        }
    ) { p ->
        Column(modifier = Modifier.padding(p).fillMaxSize().padding(16.dp)) {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(
                    items = cartItemsFromDb,
                    key = { item -> item.id }
                ) { item ->
                    ListItem(
                        headlineContent = { Text(item.name) },
                        supportingContent = { Text(item.vendor) },
                        trailingContent = { Text(String.format("RM %.2f", item.price)) }
                    )
                }
            }
            Button(
                onClick = onProceed,
                modifier = Modifier.fillMaxWidth(),
                enabled = cartItemsFromDb.isNotEmpty()
            ) {
                Text("Proceed to Order")
            }
        }
    }
}