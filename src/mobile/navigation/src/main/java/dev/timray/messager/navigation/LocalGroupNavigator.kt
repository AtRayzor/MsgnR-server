package dev.timray.messager.navigation

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf

fun <G : GroupKey> compositionLocalOfLocalGroupNavigator(): ProvidableCompositionLocal<Navigator<G>> =
    compositionLocalOf { error("No navigator is available for the current group.") }
