package dev.timray.messager.navigation.keys

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheetProperties
import kotlinx.serialization.Serializable

sealed interface ContentTypeKey
sealed interface UnderlayContentTypeKey : ContentTypeKey

sealed interface OverlayContentTypeKey : ContentTypeKey


@Serializable
object AuthContent : UnderlayContentTypeKey

@Serializable
object AppContentKey : UnderlayContentTypeKey

@Serializable
object AppSecondaryContentKey : UnderlayContentTypeKey

@Serializable
object FullscreenOverlayLayoutKey : OverlayContentTypeKey

@Serializable
object ProfileContentKey : UnderlayContentTypeKey

@Serializable
object DialogContentKey : OverlayContentTypeKey

@Serializable
object DefaultLayoutKey : UnderlayContentTypeKey

@OptIn(ExperimentalMaterial3Api::class)
data class BottomSheetContentKey(val modalBottomSheetProperties: ModalBottomSheetProperties) :
    OverlayContentTypeKey