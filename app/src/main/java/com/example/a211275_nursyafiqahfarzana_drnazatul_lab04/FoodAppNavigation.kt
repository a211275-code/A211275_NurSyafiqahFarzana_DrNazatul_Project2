package com.example.a211275_nursyafiqahfarzana_drnazatul_lab04

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.ui.SummaryScreen
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.ui.screens.*

enum class FoodScreen { Home, CampusCafes, Cart, Checkout, Summary, Favourites, Account, History }

@Composable
fun FoodAppNavigation(
    viewModel: FoodViewModel,
    navController: NavHostController = rememberNavController()
) {
    val uiState by viewModel.uiState.collectAsState()
    val databaseCartItems by viewModel.databaseCartItems.collectAsState()
    val catalogItems by viewModel.allCatalogItems.collectAsState()

    NavHost(
        navController = navController,
        startDestination = FoodScreen.Home.name
    ) {
        composable(route = FoodScreen.Home.name) {
            Lab3FoodInterface(
                cartCount = databaseCartItems.size,
                favouriteItems = uiState.favouriteItems,
                databaseCatalogItems = catalogItems,
                onSearchQuerySubmitted = { query -> viewModel.updateSearchQuery(query) },
                onAddToCart = { viewModel.addToCart(it) },
                onToggleFavourite = { viewModel.toggleFavourite(it) },
                onFetchNutrition = { item -> viewModel.fetchIngredientsForLocalFood(item) }, // 🌍 Connected to Open Food Facts Text Search
                onGoToCafes = { navController.navigate(FoodScreen.CampusCafes.name) },
                onGoToCart = { navController.navigate(FoodScreen.Cart.name) },
                onGoToFavourites = { navController.navigate(FoodScreen.Favourites.name) },
                onGoToAccount = { navController.navigate(FoodScreen.Account.name) }
            )
        }

        composable(route = FoodScreen.CampusCafes.name) {
            CampusCafesScreen(
                uiState = uiState,
                catalogItems = catalogItems,
                onTriggerSensorScan = {
                    viewModel.refreshUserCoordinates()
                },
                onFetchNutrition = { foodItem ->
                    viewModel.fetchIngredientsForLocalFood(foodItem) // 🌍 Dynamic Open Food Facts Verification
                },
                onClaimFood = { foodItem ->
                    viewModel.addToCart(foodItem)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = FoodScreen.Cart.name) {
            CartScreen(
                uiState = uiState,
                cartItemsFromDb = databaseCartItems,
                onProceed = { navController.navigate(FoodScreen.Checkout.name) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = FoodScreen.Checkout.name) {
            CheckoutScreen(
                onConfirm = { name, note ->
                    viewModel.setCustomerInfo(name, note)
                    navController.navigate(FoodScreen.Summary.name)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = FoodScreen.Summary.name) {
            SummaryScreen(
                uiState = uiState,
                cartItemsFromDb = databaseCartItems,
                onReset = {
                    viewModel.clearCart()
                    navController.popBackStack(FoodScreen.Home.name, inclusive = false)
                }
            )
        }

        composable(route = FoodScreen.Favourites.name) {
            FavouritesScreen(
                uiState = uiState,
                onRemoveFavourite = { viewModel.toggleFavourite(it) },
                onItemClick = { favoriteItem ->
                    viewModel.clearCart()
                    viewModel.addToCart(favoriteItem)
                    navController.navigate(FoodScreen.Checkout.name)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = FoodScreen.Account.name) {
            AccountScreen(
                onGoToHistory = { navController.navigate(FoodScreen.History.name) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = FoodScreen.History.name) {
            HistoryScreen(
                onBack = { navController.popBackStack() },
                onAddToCart = { item -> viewModel.addToCart(item) },
                onGoToCart = { navController.navigate(FoodScreen.Cart.name) }
            )
        }
    }
}