package dev.timray.messager.work.utils.emojis

data class UnicodeEmoji(
    val codePoints: String,
    val emoji: String,
    val emojiVersion: String,
    val name: String,
)

data class UnicodeEmojiSubgroup(
    val name: String,
    val emojis: List<UnicodeEmoji>,
)

data class UnicodeEmojiGroup(
    val name: String,
    val subgroups: List<UnicodeEmojiSubgroup>,
)

data class UnicodeEmojiSet(
    val version: String,
    val date: String,
    val groups: List<UnicodeEmojiGroup>,
)
