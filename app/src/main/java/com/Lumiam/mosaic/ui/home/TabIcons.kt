package com.Lumiam.mosaic.ui.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector

/** Maps `Tab.iconKey` to an icon. Unknown keys (custom tabs) fall back to a generic one. */
fun tabIcon(iconKey: String): ImageVector = when (iconKey) {
    "games" -> Icons.Filled.SportsEsports
    "movies" -> Icons.Filled.Movie
    "books" -> Icons.AutoMirrored.Filled.MenuBook
    "recipes" -> Icons.Filled.Restaurant
    else -> Icons.Filled.GridView
}
