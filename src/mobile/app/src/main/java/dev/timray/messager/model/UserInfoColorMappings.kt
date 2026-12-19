package dev.timray.messager.model

import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import dev.timray.messager.core.accounts.UserInfo

fun UserInfo.Onboarded.getFallbackColor(): Color = Color(fallbackColor.toColorInt())
