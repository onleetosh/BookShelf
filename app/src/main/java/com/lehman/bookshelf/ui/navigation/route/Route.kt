package com.lehman.bookshelf.ui.navigation.route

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