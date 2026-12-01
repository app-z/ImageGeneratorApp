package com.kmp.imagegeneratorapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kmp.imagegeneratorapp.core.navigation.MainFlowRoute
import com.kmp.imagegeneratorapp.core.theme.GeniPicTheme
import com.kmp.imagegeneratorapp.core.ui.AppIcons
import com.kmp.imagegeneratorapp.core.ui.BottomNavItem
import com.kmp.imagegeneratorapp.core.ui.GeniPicBottomBar
import com.kmp.imagegeneratorapp.feature.discover.presentation.discover.DiscoverRoute
import com.kmp.imagegeneratorapp.feature.gallery.presentation.gallery.GalleryRoute
import com.kmp.imagegeneratorapp.feature.generate.presentation.generate.GenerateRoute
import com.kmp.imagegeneratorapp.feature.notifications.presentation.notifications.NotificationsRoute
import com.kmp.imagegeneratorapp.feature.onboarding.presentation.onboarding.OnboardingRoute
import com.kmp.imagegeneratorapp.feature.result.presentation.result.ResultRoute
import com.kmp.imagegeneratorapp.feature.settings.presentation.settings.SettingsRoute

/** Точка входа приложения. MainFlow; Login/SignUp не входят в состав. */
@Composable
fun App() {
    GeniPicTheme {
        val navController = rememberNavController()

        NavHost(
            navController = navController,
            startDestination = MainFlowRoute.ONBOARDING,
        ) {
            composable(MainFlowRoute.ONBOARDING) {
                OnboardingRoute(
                    onNavigateToHome = {
                        navController.navigate(MainFlowRoute.HOME) {
                            popUpTo(MainFlowRoute.ONBOARDING) { inclusive = true }
                        }
                    },
                )
            }

            composable(
                route = "${MainFlowRoute.HOME}?${MainFlowRoute.HOME_PROMPT_ARG}={${MainFlowRoute.HOME_PROMPT_ARG}}",
                arguments = listOf(
                    navArgument(MainFlowRoute.HOME_PROMPT_ARG) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                ),
            ) { backStackEntry ->
                val initialPrompt = backStackEntry.savedStateHandle.get<String>(MainFlowRoute.HOME_PROMPT_ARG)
                GenerateRoute(
                    initialPrompt = initialPrompt,
                    onNavigateToResult = { navController.navigate(MainFlowRoute.RESULT) },
                    onNavigateToNotifications = { navController.navigateSingleTop(MainFlowRoute.NOTIFICATIONS) },
                    onNavigateToDiscover = { navController.navigateSingleTop(MainFlowRoute.DISCOVER) },
                    onNavigateToSettings = { navController.navigateSingleTop(MainFlowRoute.SETTINGS) },
                    bottomBar = { GeniPicBottomNav(navController, selected = MainFlowRoute.HOME) },
                )
            }

            composable(MainFlowRoute.RESULT) {
                ResultRoute(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToNotifications = { navController.navigateSingleTop(MainFlowRoute.NOTIFICATIONS) },
                    onNavigateToDiscover = { navController.navigateSingleTop(MainFlowRoute.DISCOVER) },
                    onNavigateToSettings = { navController.navigateSingleTop(MainFlowRoute.SETTINGS) },
                    bottomBar = { GeniPicBottomNav(navController, selected = MainFlowRoute.HOME) },
                )
            }

            composable(MainFlowRoute.GALLERY) {
                GalleryRoute(
                    onNavigateToHome = { navController.navigateSingleTop(MainFlowRoute.HOME) },
                    onNavigateToNotifications = { navController.navigateSingleTop(MainFlowRoute.NOTIFICATIONS) },
                    onNavigateToDiscover = { navController.navigateSingleTop(MainFlowRoute.DISCOVER) },
                    onNavigateToSettings = { navController.navigateSingleTop(MainFlowRoute.SETTINGS) },
                    bottomBar = { GeniPicBottomNav(navController, selected = MainFlowRoute.GALLERY) },
                )
            }

            composable(MainFlowRoute.NOTIFICATIONS) {
                NotificationsRoute(
                    onNavigateToHome = { navController.navigateSingleTop(MainFlowRoute.HOME) },
                    onNavigateToNotifications = { },
                    onNavigateToDiscover = { navController.navigateSingleTop(MainFlowRoute.DISCOVER) },
                    onNavigateToSettings = { navController.navigateSingleTop(MainFlowRoute.SETTINGS) },
                    bottomBar = { GeniPicBottomNav(navController, selected = MainFlowRoute.NOTIFICATIONS) },
                )
            }

            composable(MainFlowRoute.SETTINGS) {
                SettingsRoute(
                    onNavigateBack = { navController.popBackStack() },
                )
            }

            composable(MainFlowRoute.DISCOVER) {
                DiscoverRoute(
                    onNavigateToHomeWithPrompt = { prompt ->
                        navController.navigate(MainFlowRoute.homeWithPrompt(prompt))
                    },
                    onNavigateToHome = { navController.navigateSingleTop(MainFlowRoute.HOME) },
                    onNavigateToNotifications = { navController.navigateSingleTop(MainFlowRoute.NOTIFICATIONS) },
                    onNavigateToDiscover = { },
                    onNavigateToSettings = { navController.navigateSingleTop(MainFlowRoute.SETTINGS) },
                    bottomBar = { GeniPicBottomNav(navController, selected = MainFlowRoute.DISCOVER) },
                )
            }
        }
    }
}

private val bottomNavItems = listOf(
    BottomNavItem(route = MainFlowRoute.HOME, icon = AppIcons.Image, contentDescription = "Home"),
    BottomNavItem(route = MainFlowRoute.DISCOVER, icon = AppIcons.Discovery, contentDescription = "Discover"),
    BottomNavItem(route = MainFlowRoute.GALLERY, icon = AppIcons.Gallery, contentDescription = "Gallery"),
    BottomNavItem(route = MainFlowRoute.NOTIFICATIONS, icon = AppIcons.Bell, contentDescription = "Notifications"),
)

@Composable
private fun GeniPicBottomNav(navController: NavHostController, selected: String) {
    GeniPicBottomBar(
        items = bottomNavItems,
        selectedRoute = selected,
        onItemClick = { item ->
            navController.navigateSingleTop(item.route)
        },
    )
}

private fun NavHostController.navigateSingleTop(route: String) {
    navigate(route) {
        launchSingleTop = true
        restoreState = true
        popUpTo(graph.findStartDestination().id) { saveState = true }
    }
}
