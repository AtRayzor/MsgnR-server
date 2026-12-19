package dev.timray.messager.layout

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember

sealed interface WindowSize {
    object Compact: WindowSize
    object Medium: WindowSize
    object Expanded: WindowSize
}

@Composable
fun rememberWindowSize(): WindowSize {
   val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass

   return remember(windowSizeClass) {
       when(windowSizeClass.minWidthDp) {
           600 -> WindowSize.Medium
           840 -> WindowSize.Expanded
           else -> WindowSize.Compact
       }
   }
}

val LocalWindowSize = compositionLocalOf<WindowSize> { WindowSize.Compact }