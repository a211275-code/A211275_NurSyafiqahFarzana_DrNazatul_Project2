package com.example.a211275_nursyafiqahfarzana_drnazatul_lab04

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlinx.coroutines.launch
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data.FoodItem
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.ui.theme.*
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.ui.components.ExpandableFoodCard
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext

@Composable
fun getFoodDrawableId(imageName: String): Int {
    val context = LocalContext.current
    return remember(imageName) {
        val resId = context.resources.getIdentifier(
            imageName,
            "drawable",
            context.packageName
        )
        if (resId != 0) resId else android.R.drawable.ic_menu_gallery
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun Lab3FoodInterface(
    cartCount: Int,
    favouriteItems: List<FoodItem>,
    databaseCatalogItems: List<FoodItem>,
    onSearchQuerySubmitted: (String) -> Unit,
    onAddToCart: (FoodItem) -> Unit,
    onToggleFavourite: (FoodItem) -> Unit,
    onFetchNutrition: (FoodItem) -> Unit,
    onGoToCafes: () -> Unit,
    onGoToCart: () -> Unit,
    onGoToFavourites: () -> Unit,
    onGoToAccount: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var isSearchMode by remember { mutableStateOf(false) }
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

    val filteredItems = remember(databaseCatalogItems, searchQuery) {
        databaseCatalogItems.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                    it.vendor.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(LightSurface).padding(top = 35.dp)) {
                Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (isSearchMode) {
                        IconButton(onClick = { isSearchMode = false; searchQuery = ""; onSearchQuerySubmitted("") }) {
                            Icon(Icons.Default.ArrowBack, null, tint = PrimaryBlue)
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onGoToCafes() }
                        ) {
                            Icon(Icons.Default.LocationOn, null, tint = PrimaryBlue)
                            Text("UKM Campus...", modifier = Modifier.padding(start = 8.dp), fontWeight = FontWeight.Medium)
                        }
                    }

                    if (!isSearchMode) {
                        IconButton(onClick = onGoToCafes) {
                            Icon(Icons.Default.Refresh, contentDescription = "Scan GPS Location", tint = PrimaryBlue)
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    IconButton(onClick = onGoToCart) {
                        BadgedBox(badge = { if(cartCount > 0) Badge { Text("$cartCount") } }) {
                            Icon(Icons.Default.ShoppingCart, null, tint = PrimaryBlue)
                        }
                    }
                }
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { query ->
                        searchQuery = query
                        isSearchMode = query.isNotEmpty()
                        onSearchQuerySubmitted(query)
                    },
                    placeholder = { Text("Search UKM cafes & meals near you", fontSize = 14.sp) },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(20.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = ""; isSearchMode = false; onSearchQuerySubmitted("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear Input")
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White
                    )
                )
            }
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Default.Home, null) }, label = { Text("HOME") })
                NavigationBarItem(selected = false, onClick = onGoToFavourites, icon = { Icon(Icons.Default.Favorite, null) }, label = { Text("SAVED") })
                NavigationBarItem(selected = false, onClick = onGoToAccount, icon = { Icon(Icons.Default.Person, null) }, label = { Text("ACCOUNT") })
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color(0xFFF5F9FF))
        ) {
            if (!isSearchMode) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth()) {
                        HorizontalPager(state = pagerState, modifier = Modifier.height(140.dp).fillMaxWidth()) { page ->
                            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier.fillMaxSize().background(
                                        Brush.horizontalGradient(listOf(Color(0xFF1976D2), Color(0xFF42A5F5)))
                                    ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val promos = listOf("50% OFF PUSANIKA AFTER 4PM", "RM3 STUDENT MEALS", "CLEARANCE AT CAFE KPZ")
                                    Text(promos[page], color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                        }
                        IconButton(
                            onClick = { scope.launch { pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0)) } },
                            modifier = Modifier.align(Alignment.CenterStart)
                        ) {
                            Icon(Icons.Default.KeyboardArrowLeft, null, tint = Color.White)
                        }
                        IconButton(
                            onClick = { scope.launch { pagerState.animateScrollToPage((pagerState.currentPage + 1).coerceAtMost(2)) } },
                            modifier = Modifier.align(Alignment.CenterEnd)
                        ) {
                            Icon(Icons.Default.KeyboardArrowRight, null, tint = Color.White)
                        }
                    }
                }

                item {
                    Text(
                        text = "Meals Near You",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }

            items(filteredItems, key = { it.id }) { item ->
                val isFavorite = favouriteItems.any { it.id == item.id }

                ExpandableFoodCard(
                    item = item,
                    onAddToCart = { onAddToCart(item) },
                    onToggleFavourite = { onToggleFavourite(item) },
                    isFavourite = isFavorite,
                    onExpandCard = { onFetchNutrition(item) } // 🚀 Automatically requests Open Food Facts!
                )
            }

            if (filteredItems.isEmpty() && searchQuery.isNotEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No active cloud matches found for '$searchQuery'.",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}