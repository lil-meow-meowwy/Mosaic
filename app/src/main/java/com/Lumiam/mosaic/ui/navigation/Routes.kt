package com.Lumiam.mosaic.ui.navigation

import kotlinx.serialization.Serializable

/**
 * Typed top-level routes. Switching between tabs is NOT navigation (tabs are dynamic and live
 * inside [HomeRoute]); navigation is for leaving the tab shell, e.g. Settings now, item detail
 * and edit screens in the `feature/items-*` branches.
 */
@Serializable
data object HomeRoute

@Serializable
data object SettingsRoute
