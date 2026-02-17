package dev.timray.messager.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface Section : NavKey {
    @Serializable
    object Welcome: Section

    @Serializable
    object Auth : Section

    @Serializable
    object App : Section
}