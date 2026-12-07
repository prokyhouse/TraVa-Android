package com.prokodev.trava.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.prokodev.trava.R
import com.prokodev.trava.domain.FeedType
import com.prokodev.trava.domain.MediaItem
import com.prokodev.trava.feature.about.AboutScreen
import com.prokodev.trava.feature.details.DetailsScreen
import com.prokodev.trava.feature.feed.FeedScreen
import com.prokodev.trava.feature.home.HomeScreen
import com.prokodev.trava.feature.person.PersonScreen
import com.prokodev.trava.ui.theme.TraVaTheme

private enum class Tab(val route: Any, @StringRes val label: Int, @StringRes val title: Int = label) {
    HOME(HomeRoute, R.string.nav_home),
    POPULAR(PopularRoute, R.string.nav_popular_short, R.string.feed_popular_movies),
    UPCOMING(UpcomingRoute, R.string.nav_soon_short, R.string.feed_upcoming),
    TOP(TopRoute, R.string.nav_top_short, R.string.feed_top_movies),
    SERIES(SeriesRoute, R.string.nav_series),
}

@Composable
private fun Tab.icon(): ImageVector = when (this) {
    Tab.HOME -> Icons.Filled.Home
    Tab.POPULAR -> Icons.Filled.ThumbUp
    Tab.UPCOMING -> ImageVector.vectorResource(R.drawable.ic_movie)
    Tab.TOP -> Icons.Filled.Star
    Tab.SERIES -> ImageVector.vectorResource(R.drawable.ic_tv)
}

@Composable
fun TraVaRoot() {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val tab = Tab.entries.firstOrNull { entry?.destination?.hasRoute(it.route::class) == true }
    NavigationLayout(tab, navController::selectTab) {
        val openMedia: (MediaItem) -> Unit = { navController.navigate(DetailsRoute.from(it)) }
        val back: () -> Unit = { navController.popBackStack() }
        NavHost(navController = navController, startDestination = HomeRoute) {
            composable<HomeRoute> {
                HomeScreen(
                    onOpenMedia = openMedia,
                    onOpenPopular = { navController.selectTab(Tab.POPULAR) },
                    onAbout = { navController.navigate(AboutRoute) },
                )
            }
            composable<PopularRoute> { FeedScreen(FeedType.POPULAR_MOVIES, openMedia) }
            composable<UpcomingRoute> { FeedScreen(FeedType.UPCOMING, openMedia) }
            composable<TopRoute> { FeedScreen(FeedType.TOP_MOVIES, openMedia) }
            composable<SeriesRoute> { FeedScreen(FeedType.POPULAR_TV, openMedia) }
            composable<DetailsRoute> { entry ->
                DetailsScreen(
                    route = entry.toRoute(), onBack = back, onOpenMedia = openMedia,
                    onOpenPerson = { id, name, photo -> navController.navigate(PersonRoute(id, name, photo)) },
                )
            }
            composable<PersonRoute> { PersonScreen(route = it.toRoute(), onBack = back) }
            composable<AboutRoute> { AboutScreen(onBack = back) }
        }
    }
}

private fun NavHostController.selectTab(tab: Tab) {
    if (currentDestination?.hasRoute(tab.route::class) == true) return
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun NavigationLayout(active: Tab?, onSelect: (Tab) -> Unit, content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val scale = LocalDensity.current.fontScale
        val rail = maxWidth >= 600.dp && maxHeight >= (430 * scale.coerceAtLeast(1f)).dp
        val compactMenu = maxWidth < (320 * scale.coerceAtLeast(1f)).dp || maxHeight < 390.dp
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (active != null && !rail) {
                    if (compactMenu) SectionMenu(active, onSelect) else BottomTabs(active, onSelect)
                }
            },
        ) { padding ->
            Row(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
                if (active != null && rail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                        Tab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = active == tab, onClick = { onSelect(tab) },
                                icon = { Icon(tab.icon(), null) },
                                label = { Text(stringResource(tab.label)) },
                                alwaysShowLabel = true,
                                colors = NavigationRailItemDefaults.colors(
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                ),
                            )
                        }
                    }
                }
                Box(Modifier.weight(1f).fillMaxHeight()) { content() }
            }
        }
    }
}

@Composable
private fun BottomTabs(active: Tab, onSelect: (Tab) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Tab.entries.forEach { tab ->
            NavigationBarItem(
                selected = active == tab, onClick = { onSelect(tab) },
                icon = { Icon(tab.icon(), null) }, label = { Text(stringResource(tab.label)) },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primary,
                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }
    }
}

@Composable
private fun SectionMenu(active: Tab, onSelect: (Tab) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
            TextButton(onClick = { expanded = true }) {
                Icon(Icons.Filled.Menu, null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.nav_sections, stringResource(active.title)))
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                Tab.entries.forEach { tab ->
                    DropdownMenuItem(
                        text = { Text(stringResource(tab.title)) },
                        leadingIcon = { Icon(tab.icon(), null) },
                        trailingIcon = if (tab == active) { { Icon(Icons.Filled.Check, null) } } else null,
                        modifier = Modifier.semantics { selected = tab == active },
                        onClick = { expanded = false; onSelect(tab) },
                    )
                }
            }
        }
    }
}

@Preview(name = "Five destinations", locale = "ru", widthDp = 360, heightDp = 640)
@Preview(name = "Large text navigation", locale = "ru", widthDp = 360, heightDp = 640, fontScale = 2f)
@Composable
private fun NavigationPreview() {
    TraVaTheme { NavigationLayout(Tab.TOP, {}) {} }
}
