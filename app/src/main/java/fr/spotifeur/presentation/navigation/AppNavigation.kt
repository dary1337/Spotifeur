package fr.spotifeur.presentation.navigation

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import fr.spotifeur.SpotifeurModel
import fr.spotifeur.data.preferences.AppSettings
import fr.spotifeur.presentation.screens.AlbumDetailScreen
import fr.spotifeur.presentation.screens.ArtistDetailScreen
import fr.spotifeur.presentation.screens.EqualizerScreen
import fr.spotifeur.presentation.screens.HomeScreen
import fr.spotifeur.presentation.screens.LibraryScreen
import fr.spotifeur.presentation.screens.PlaylistDetailScreen
import fr.spotifeur.presentation.screens.SearchScreen
import fr.spotifeur.presentation.screens.SettingsCategoryScreen
import fr.spotifeur.presentation.screens.SettingsScreen
import java.net.URLDecoder

@Composable
fun AppNavigation(
    model: SpotifeurModel,
    navController: NavHostController,
    paddingValues: PaddingValues,
    onSearchBarActiveChange: (Boolean) -> Unit,
) {
    // The tab chosen in the settings applies at the next start, not while navigating.
    val defaultTab = androidx.compose.runtime.remember { model.ui.settings.value.defaultTab }
    val widthPx = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.width
    NavHost(
        navController = navController,
        startDestination = when (defaultTab) {
            AppSettings.TAB_SEARCH -> Screen.Search.route
            AppSettings.TAB_LIBRARY -> Screen.Library.route
            else -> Screen.Home.route
        },
        enterTransition = { if (isTabSwitch()) fadeThroughEnter() else pushEnter() },
        exitTransition = { if (isTabSwitch()) fadeThroughExit() else pushExit() },
        popEnterTransition = { if (isTabSwitch()) fadeThroughEnter() else popEnter() },
        popExitTransition = { if (isTabSwitch()) fadeThroughExit() else popExit(widthPx) },
    ) {
        destination(Screen.Home.route) { HomeScreen(model, navController, paddingValues) }
        destination(Screen.Search.route) { SearchScreen(model, navController, paddingValues, onSearchBarActiveChange) }
        destination(Screen.Library.route) { LibraryScreen(model, navController, paddingValues) }
        destination(Screen.Settings.route) { SettingsScreen(model, navController) }
        destination(Screen.History.route) { fr.spotifeur.presentation.screens.HistoryScreen(model, navController) }
        destination(Screen.GoogleSignIn.route) { fr.spotifeur.presentation.screens.GoogleSignInScreen(model, navController) }
        destination(
            Screen.Convert.route,
            listOf(navArgument("playlistId") { type = NavType.StringType }, navArgument("target") { type = NavType.StringType }),
        ) { entry ->
            val id = URLDecoder.decode(entry.arguments?.getString("playlistId").orEmpty(), "UTF-8")
            fr.spotifeur.presentation.screens.ConvertScreen(model, navController, id, entry.arguments?.getString("target").orEmpty())
        }
        destination(Screen.Equalizer.route) { EqualizerScreen(navController = navController, playerViewModel = model.ui) }
        destination(
            Screen.SettingsCategory.route,
            listOf(navArgument("categoryId") { type = NavType.StringType }),
        ) { entry -> SettingsCategoryScreen(model, navController, entry.arguments?.getString("categoryId").orEmpty()) }
        destination(
            Screen.PlaylistDetail.route,
            listOf(navArgument("playlistId") { type = NavType.StringType }),
        ) { entry ->
            val id = URLDecoder.decode(entry.arguments?.getString("playlistId").orEmpty(), "UTF-8")
            PlaylistDetailScreen(model, navController, id)
        }
        destination(
            Screen.AlbumDetail.route,
            listOf(navArgument("albumId") { type = NavType.LongType }),
        ) { entry -> AlbumDetailScreen(model, navController, entry.arguments?.getLong("albumId") ?: -1L) }
        destination(
            Screen.ArtistDetail.route,
            listOf(navArgument("artistId") { type = NavType.LongType }),
        ) { entry -> ArtistDetailScreen(model, navController, entry.arguments?.getLong("artistId") ?: -1L) }
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch(): Boolean =
    TabSwitch.isRecent() && isMainRootRoute(initialState.destination.route) && isMainRootRoute(targetState.destination.route)

private fun NavGraphBuilder.destination(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit,
) = composable(route, arguments) { entry ->
    Box(Modifier.navigationFrame(this)) { content(entry) }
}
