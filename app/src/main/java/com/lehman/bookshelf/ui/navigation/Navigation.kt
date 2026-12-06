package com.lehman.bookshelf.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import androidx.navigation.*
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.lehman.bookshelf.R
import com.lehman.bookshelf.ui.navigation.route.*
import com.lehman.bookshelf.ui.view.BrowseView
import com.lehman.bookshelf.ui.view.CatalogView
import com.lehman.bookshelf.ui.viewmodel.search.ViewModelBrowse
import com.lehman.bookshelf.ui.viewmodel.shelf.ViewModelCatalog

@Composable
fun AppNavSystem(viewModelFactory: ViewModelProvider.Factory) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val tabs = listOf(
        TopLevelTab(stringResource(R.string.browse), Icons.Filled.Search, RouteBrowse),
        TopLevelTab(stringResource(R.string.catalog), Icons.Filled.Favorite, RouteCatalog)
    )
    Scaffold(
        bottomBar = {
            AppNavBar(navCtrl = navController, currentDest = backStack?.destination, tabs = tabs)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = RouteBrowse,
            modifier = Modifier.padding(innerPadding)
        ) {
            navigateBrowse(viewModelFactory)
            navigateCatalog(viewModelFactory)
        }
    }
}
@Composable
private fun AppNavBar(navCtrl: NavHostController, currentDest: NavDestination?, tabs: List<TopLevelTab>) {
    NavigationBar {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = currentDest?.hierarchy?.any { it.hasRoute(tab.route::class) } == true,
                onClick = {
                    navCtrl.navigate(tab.route) {
                        popUpTo(navCtrl.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(tab.label, fontSize = 20.sp) }
            )
        }
    }
}
private fun NavGraphBuilder.navigateBrowse(factory: ViewModelProvider.Factory) {
    composable<RouteBrowse>{
        BrowseView(viewModel = viewModel<ViewModelBrowse>(factory = factory))
    }
}
private fun NavGraphBuilder.navigateCatalog(factory: ViewModelProvider.Factory) {
    composable<RouteCatalog> {
        CatalogView(viewModel = viewModel<ViewModelCatalog>(factory = factory))
    }
}