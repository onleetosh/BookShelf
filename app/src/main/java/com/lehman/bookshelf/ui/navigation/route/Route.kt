package com.lehman.bookshelf.ui.navigation.route

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

@Serializable
object RouteBrowse
@Serializable
object RouteCatalog
data class TopLevelTab(
    val label: String,
    val icon: ImageVector,
    val route: Any
)
val tabs = listOf(
    TopLevelTab("Browse", Icons.Filled.Search, RouteBrowse),
    TopLevelTab("Catalog", Icons.Filled.Favorite, RouteCatalog)
)