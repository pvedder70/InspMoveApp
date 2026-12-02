package de.inspectius.move.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import de.inspectius.move.ui.items.ItemDetailScreen
import de.inspectius.move.ui.items.ItemListScreen
import de.inspectius.move.ui.login.LoginScreen
import de.inspectius.move.ui.permission.AreaSelectionScreen
import de.inspectius.move.ui.permission.PermissionsScreen
import de.inspectius.move.ui.permission.defaultAreas

@Composable
fun AppNavHost(session: SessionViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    val loggedIn by session.isLoggedIn.collectAsStateWithLifecycle()
    val isLoggedIn = loggedIn ?: return // Zustand noch nicht geladen

    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) AreaSelectionRoute  else LoginRoute,
    ) {
        composable<LoginRoute> { LoginScreen() }
        composable<ItemListRoute> {
            ItemListScreen(onItemClick = { id, cat ->
                navController.navigate(ItemDetailRoute(id, cat)) } )
        }
        composable<ItemDetailRoute> {
            ItemDetailScreen(onBack = { navController.popBackStack() })
        }
        composable<AreaSelectionRoute> {
            AreaSelectionScreen(areas = defaultAreas, onAreaClick = {
                if (it.id == "kueche") {
                    navController.navigate(PermissionsRoute) { popUpTo<LoginRoute> { inclusive = true } }
                }

            } ,{})
        }
        composable<PermissionsRoute> {
            PermissionsScreen(onContinue = { navController.popBackStack() })
        }
    }

    // Login/Logout (auch durch fehlgeschlagenen Token-Refresh) steuert die Navigation
    LaunchedEffect(isLoggedIn) {
        val onLogin = navController.currentDestination?.hasRoute<LoginRoute>() == true
        if (isLoggedIn && onLogin) {
            navController.navigate(PermissionsRoute) { popUpTo<LoginRoute> { inclusive = true } }

        } else if (!isLoggedIn && !onLogin) {
            navController.navigate(LoginRoute) { popUpTo(navController.graph.id) { inclusive = true } }
        }
    }
}