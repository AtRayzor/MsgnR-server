package dev.timray.messager.layout

import dev.timray.messager.navigation.Location

data class AppLayoutState(val currentLocation: Location<*, *>, val userDisplayName: String)