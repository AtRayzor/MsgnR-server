package dev.timray.messager.navigation

import androidx.compose.runtime.compositionLocalOf

val LocalGroupKey = compositionLocalOf<GroupKey> { AppGroupKey }
val LocalNavigatorMap = compositionLocalOf { mapOf<GroupKey, Navigator<out GroupKey>>() }
