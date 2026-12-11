package com.Lumiam.mosaic.ui.navigation

import kotlinx.serialization.Serializable

/**
 * Typed top-level routes. Switching between tabs is NOT navigation (tabs are dynamic and live
 * inside [HomeRoute]); navigation is for leaving the tab shell.
 */
@Serializable
data object HomeRoute

@Serializable
data object SettingsRoute

@Serializable
data class ItemDetailRoute(val itemId: String)

/** [itemId] = null means "add a new item to [tabId]". */
@Serializable
data class ItemEditRoute(val tabId: String, val itemId: String? = null)
