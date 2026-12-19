package dev.timray.messager.components.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import dev.timray.messager.components.common.Avatar
import dev.timray.messager.components.common.AvatarSize
import dev.timray.messager.core.chats.MessageReactionGroup
import dev.timray.messager.ui.theme.LocalTheme
import dev.timray.messager.ui.theme.LocalTypography
import dev.timray.messager.ui.theme.MessageRTheme
import dev.timray.messager.ui.theme.lightColorScheme
import kotlin.math.abs

fun generateColor(
    id: String,
    title: String,
): Color {
    val hash = id.hashCode() + 17 * title.hashCode()
    val hue = abs(hash % 360)
    return Color.hsl(hue.toFloat(), 0.5f, 0.4f)
}

enum class MemberType {
    User,
    Contact,
}

data class ChatBubbleInsetColors(
    val surface: Color = lightColorScheme.surface,
    val margin: Color = Color.Unspecified,
    val content: Color = lightColorScheme.onSurface,
)

val LocalInsetColors = compositionLocalOf { ChatBubbleInsetColors() }
private val LocalMemberType = compositionLocalOf { MemberType.Contact }

@Composable
private fun rememberInsetColors(
    memberType: MemberType,
    isDark: Boolean,
): ChatBubbleInsetColors {
    val theme = LocalTheme.current

    return when (memberType) {
        MemberType.User -> {
            ChatBubbleInsetColors(
                surface = if (!isDark) theme.colorScheme.secondaryFixed else theme.colorScheme.secondaryContainer,
                margin = if (!isDark) theme.colorScheme.surfaceBright else theme.colorScheme.surfaceDim,
                content = if (!isDark) theme.colorScheme.onSecondaryFixedVariant else theme.colorScheme.onSecondaryContainer,
            )
        }

        MemberType.Contact -> {
            ChatBubbleInsetColors(
                surface = if (!isDark) theme.palettes.secondary.l95 else theme.colorScheme.surfaceContainerHighest,
                margin = if (!isDark) theme.colorScheme.surfaceBright else theme.colorScheme.surfaceDim,
                content = if (!isDark) theme.colorScheme.onSecondaryFixedVariant else theme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun ChatBubbleInset(
    title: String,
    modifier: Modifier = Modifier,
    memberType: MemberType = MemberType.Contact,
    onCanceled: (() -> Unit)? = null,
    avatar: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val theme = LocalTheme.current
    val colors = rememberInsetColors(memberType, theme.isDarkTheme)

    val insetShape =
        when (memberType) {
            MemberType.User -> {
                RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 2.dp,
                    bottomStart = 16.dp,
                    bottomEnd = 16.dp,
                )
            }

            MemberType.Contact -> {
                RoundedCornerShape(
                    topStart = 2.dp,
                    topEnd = 16.dp,
                    bottomStart = 16.dp,
                    bottomEnd = 16.dp,
                )
            }
        }

    val outerModifier =
        Modifier.let {
            val baseModifier =
                it
                    .clip(shape = insetShape)
                    .background(color = colors.margin)

            when (memberType) {
                MemberType.User -> {
                    baseModifier
                        .padding(start = 2.dp, end = 8.dp, top = 2.dp, bottom = 2.dp)
                }

                MemberType.Contact -> {
                    baseModifier
                        .padding(start = 8.dp, end = 2.dp, top = 2.dp, bottom = 2.dp)
                }
            }
        }

    Row(modifier = outerModifier) {
        if (memberType == MemberType.Contact) {
            if (avatar != null) {
                Box(modifier = Modifier.padding(end = 4.dp, top = 4.dp)) {
                    avatar()
                }
                Spacer(modifier = Modifier.width(2.dp))
            } else {
                Spacer(modifier = Modifier.width(16.dp))
            }
        }

        Column(
            modifier =
                Modifier
                    .clip(shape = insetShape)
                    .background(color = colors.surface)
                    .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    title,
                    style =
                        LocalTypography
                            .current.labelMedium
                            .copy(fontWeight = FontWeight.SemiBold, color = colors.content),
                )
                if (onCanceled != null) {
                    CompositionLocalProvider(LocalContentColor provides colors.content) {
                        Icon(
                            modifier =
                                Modifier
                                    .size(16.dp)
                                    .clickable(onClick = onCanceled),
                            imageVector = Icons.Outlined.Cancel,
                            contentDescription = null,
                            tint = colors.content,
                        )
                    }
                }
            }
            Box {
                CompositionLocalProvider(LocalContentColor provides colors.content) {
                    content()
                }
            }
        }

        if (memberType == MemberType.User) {
            Box(modifier = Modifier.width(32.dp))
        }
    }
}

@Composable
fun ChatBubble(
    id: String,
    title: String,
    time: String,
    modifier: Modifier = Modifier,
    memberType: MemberType = MemberType.Contact,
    onLongClick: () -> Unit = { },
    media: (@Composable () -> Unit)? = null,
    inset: (@Composable () -> Unit)? = null,
    reactions: @Composable () -> Unit = { },
    content: @Composable () -> Unit,
) {
    val colors = rememberChatBubbleColors(memberType, generateColor(id, title))
    val theme = LocalTheme.current
    val bubbleShape =
        when (memberType) {
            MemberType.User -> {
                RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomEnd = 2.dp,
                    bottomStart = 16.dp,
                )
            }

            MemberType.Contact -> {
                RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomEnd = 16.dp,
                    bottomStart = 2.dp,
                )
            }
        }

    Column {
        Column {
            Box(
                modifier =
                    Modifier
                        .clip(shape = bubbleShape)
                        .background(color = colors.surface)
                        .combinedClickable(onClick = { }, onLongClick = onLongClick),
            ) {
                Column(
                    modifier =
                        modifier.padding(
                            top = 8.dp,
                            start = 12.dp,
                            end = 12.dp,
                            bottom = 8.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                title,
                                color = colors.title,
                                style =
                                    theme
                                        .typography
                                        .labelLarge
                                        .copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                        HorizontalDivider(
                            modifier = modifier.fillMaxWidth(),
                            color = colors.divider,
                        )
                    }

                    if (inset != null) {
                        val insetColors = rememberInsetColors(memberType, theme.isDarkTheme)

                        CompositionLocalProvider(
                            LocalInsetColors provides insetColors,
                            LocalMemberType provides memberType,
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) { inset() }
                        }
                    }

                    if (media != null) {
                        Box {
                            media()
                        }
                    }

                    CompositionLocalProvider(
                        LocalTextStyle provides
                            theme.typography.bodyLarge.copy(color = colors.content),
                    ) {
                        content()
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            BottomMarginContent(
                memberType = memberType,
                date = {
                    Text(
                        time,
                        style = theme.typography.labelSmall,
                        color = colors.date,
                    )
                },
                reactions = {
                    CompositionLocalProvider(
                        LocalSurfaceColor provides colors.reactionSurface,
                        LocalContentColor provides colors.reactionCount,
                    ) {
                        Box {
                            reactions()
                        }
                    }
                },
            )
        }
    }
}

@Composable
private fun BottomMarginContent(
    date: @Composable () -> Unit,
    reactions: @Composable () -> Unit,
    memberType: MemberType,
) {
    val slots = listOf(date, reactions)
    val orderedSlots =
        when (memberType) {
            MemberType.User -> slots.reversed()
            MemberType.Contact -> slots
        }
    val outerModifier =
        when (memberType) {
            MemberType.User -> Modifier.padding(start = 2.dp)
            MemberType.Contact -> Modifier.padding(end = 2.dp)
        }
    val outerRowArrangement =
        when (memberType) {
            MemberType.User -> Arrangement.End
            MemberType.Contact -> Arrangement.Start
        }

    Row(
        modifier = outerModifier.fillMaxWidth(),
        horizontalArrangement = outerRowArrangement,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            orderedSlots.forEach { content -> content() }
        }
    }
}

private data class ChatBubbleColors(
    val surface: Color,
    val title: Color,
    val divider: Color,
    val content: Color,
    val date: Color,
    val reactionSurface: Color,
    val reactionCount: Color,
)

@Composable
private fun rememberChatBubbleColors(
    memberType: MemberType,
    senderColor: Color,
): ChatBubbleColors {
    val theme = LocalTheme.current
    val colorScheme = theme.colorScheme
    val isDark = theme.isDarkTheme

    return remember(colorScheme, isDark, senderColor) {
        when (memberType) {
            MemberType.User -> {
                ChatBubbleColors(
                    surface = colorScheme.primary,
                    title = colorScheme.onPrimary,
                    divider = if (!isDark) theme.palettes.primary.l50 else theme.palettes.primary.l70,
                    content = colorScheme.onPrimary,
                    date = colorScheme.outline,
                    reactionSurface = colorScheme.surfaceContainerHighest,
                    reactionCount = colorScheme.onSurfaceVariant,
                )
            }

            MemberType.Contact -> {
                ChatBubbleColors(
                    surface = if (!isDark) colorScheme.secondaryFixed else colorScheme.surfaceContainerHigh,
                    title = senderColor,
                    divider = if (!isDark) theme.palettes.secondary.l80 else theme.palettes.neutralVariant.l25,
                    content = if (!isDark) colorScheme.onSecondaryFixed else colorScheme.onSurface,
                    date = colorScheme.outline,
                    reactionSurface = colorScheme.surfaceContainerHighest,
                    reactionCount = colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PreviewTemplate(
    memberType: MemberType = MemberType.Contact,
    inset: (@Composable () -> Unit)? = null,
    darkTheme: Boolean = false,
) {
    var dialogOpen by remember { mutableStateOf(false) }
    MessageRTheme(darkTheme = darkTheme) {
        val theme = LocalTheme.current
        Box(
            modifier =
                Modifier
                    .background(color = theme.colorScheme.background)
                    .fillMaxSize(),
        ) {
            Box(modifier = Modifier.padding(40.dp)) {
                ChatBubble(
                    id = "d9_ko-sLpKl3-ld0ck",
                    title = "Jack",
                    time = "8:31 AM",
                    memberType = memberType,
                    inset = inset,
                    /*inset = {
                    },*/
                    reactions = {
                        MessageReactionsDisplay(
                            reactions =
                                listOf(
                                    MessageReactionGroup(symbol = "💗", count = 2),
                                    MessageReactionGroup(symbol = "🤞", count = 2),
                                ),
                            onReactionSelected = { },
                        )
                    },
                    onLongClick = { dialogOpen = true },
                ) {
                    Text(
                        "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Donec nec mattis magna. " +
                            "In hac habitasse platea dictumst. Ut sagittis elit sed gravida laoreet." +
                            " Pellentesque et sapien eu neque sodales accumsan id at lorem.",
                    )
                }
            }

            if (dialogOpen) {
                Dialog(onDismissRequest = { dialogOpen = false }) {
                    MessageActionsMenu("d9_ko-sLpKl3-ld0ck", onItemClicked = { })
                }
            }
        }
    }
}

@Preview
@Composable
private fun ContactLightThemePreview() {
    PreviewTemplate()
}

@Preview
@Composable
private fun ContactWithInsetLightThemePreview() {
    PreviewTemplate(
        inset = {
            ChatBubbleInset(
                "Bill",
                avatar = {
                    Avatar(
                        displayName = "Bill",
                        size = AvatarSize.Small,
                        fallbackColor = Color.Blue,
                    )
                },
            ) {
                Text(
                    "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Donec nec mattis magna. " +
                        "In hac habitasse platea dictumst. Ut sagittis elit sed gravida laoreet.",
                )
            }
        },
    )
}

@Preview
@Composable
private fun ContactWithInsetDarkThemePreview() {
    PreviewTemplate(
        darkTheme = true,
        inset = {
            ChatBubbleInset(
                "Bill",
                avatar = {
                    Avatar(
                        displayName = "Bill",
                        size = AvatarSize.Small,
                        fallbackColor = Color.Blue,
                    )
                },
            ) {
                Text(
                    "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Donec nec mattis magna. " +
                        "In hac habitasse platea dictumst. Ut sagittis elit sed gravida laoreet.",
                )
            }
        },
    )
}

@Preview
@Composable
private fun ContactDarkThemePreview() {
    PreviewTemplate(darkTheme = true)
}

@Preview
@Composable
private fun UserLightThemePreview() {
    PreviewTemplate(memberType = MemberType.User)
}

@Preview
@Composable
private fun UserWithInsetLightThemePreview() {
    PreviewTemplate(
        memberType = MemberType.User,
        inset = {
            ChatBubbleInset(
                "Bill",
                avatar = {
                    Avatar(
                        displayName = "Bill",
                        size = AvatarSize.Small,
                        fallbackColor = Color.Blue,
                    )
                },
            ) {
                Text(
                    "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Donec nec mattis magna. " +
                        "In hac habitasse platea dictumst. Ut sagittis elit sed gravida laoreet.",
                )
            }
        },
    )
}

@Preview
@Composable
private fun UserDarkThemePreview() {
    PreviewTemplate(memberType = MemberType.User, darkTheme = true)
}

@Preview
@Composable
private fun UserWithInsetDarkThemePreview() {
    PreviewTemplate(
        memberType = MemberType.User,
        darkTheme = true,
        inset = {
            ChatBubbleInset(
                "Jack",
                memberType = MemberType.User,
                avatar = {
                    Avatar(
                        displayName = "Bill",
                        size = AvatarSize.Small,
                        fallbackColor = Color.Blue,
                    )
                },
            ) {
                Text(
                    "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Donec nec mattis magna. " +
                        "In hac habitasse platea dictumst. Ut sagittis elit sed gravida laoreet.",
                )
            }
        },
    )
}
