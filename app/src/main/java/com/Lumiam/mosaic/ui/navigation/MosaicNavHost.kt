package com.Lumiam.mosaic.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.Lumiam.mosaic.ui.home.HomeScreen
import com.Lumiam.mosaic.ui.item.detail.ItemDetailScreen
import com.Lumiam.mosaic.ui.item.edit.ItemEditScreen
import com.Lumiam.mosaic.ui.settings.SettingsScreen

@Composable
fun MosaicNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
    ) {
        composable<HomeRoute> {
            HomeScreen(
                onOpenSettings = { navController.navigate(SettingsRoute) { launchSingleTop = true } },
                onOpenItem = { itemId -> navController.navigate(ItemDetailRoute(itemId)) },
                onAddItem = { tabId -> navController.navigate(ItemEditRoute(tabId = tabId)) },
            )
        }
        composable<SettingsRoute> {
            SettingsScreen(onBack = { navController.navigateUp() })
        }
        composable<ItemDetailRoute> { entry ->
            val route = entry.toRoute<ItemDetailRoute>()
            ItemDetailScreen(
                itemId = route.itemId,
                onBack = { navController.navigateUp() },
                onEdit = { tabId -> navController.navigate(ItemEditRoute(tabId = tabId, itemId = route.itemId)) },
                onDeleted = { navController.navigateUp() },
            )
        }
        composable<ItemEditRoute> { entry ->
            val route = entry.toRoute<ItemEditRoute>()
            ItemEditScreen(
                tabId = route.tabId,
                itemId = route.itemId,
                onBack = { navController.navigateUp() },
                onSaved = { navController.navigateUp() },
            )
        }
    }
}
