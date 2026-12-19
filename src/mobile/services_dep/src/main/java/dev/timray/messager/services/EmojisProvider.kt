package dev.timray.messager.services

/*interface EmojisProvider {
    val emojiSet: UnicodeEmojiSet?

    fun getAllGroups(): List<UnicodeEmojiGroup>

    fun emojiSearch(searchQuery: String): List<UnicodeEmoji>

    fun getFlattenedEmojis(): List<UnicodeEmoji>
}

@Singleton
class EmojisProviderImpl
    @Inject
    constructor(
        private val gson: Gson,
        @param:ApplicationContext
        @field:ApplicationContext
        private val context: Context,
    ) : EmojisProvider {
        override val emojiSet = loadUnicodeEmojiSet()

        override fun getAllGroups() = emojiSet.groups

        override fun emojiSearch(searchQuery: String): List<UnicodeEmoji> {
            val keyWords = searchQuery.split(Regex("\\s+")).map { it.lowercase() }
            val flattened =
                emojiSet.groups
                    .flatMap { it.subgroups }
                    .flatMap { em -> em.emojis.map { it.copy(name = it.name.lowercase()) } }
            return flattened.filter { emoji ->
                emoji.name.contains(searchQuery) ||
                    keyWords.fold(false) { acc, kw -> acc || emoji.name.contains(kw) }
            }
        }

        override fun getFlattenedEmojis(): List<UnicodeEmoji> = emojiSet.groups.flatMap { it.subgroups }.flatMap { it.emojis }

        private fun loadUnicodeEmojiSet(): UnicodeEmojiSet {
            val json =
                context
                    .resources
                    .openRawResource(R.raw.emoji)
                    .bufferedReader()
                    .use { it.readText() }

            val set = gson.fromJson(json, UnicodeEmojiSet::class.java)

            if (set == null) {
                Log.e("EmojisService", "The JSON resource file could not be deserialized.")
            }

            return set.copy(groups = normalizeData(set.groups))
        }
    }

private fun normalizeData(groups: List<UnicodeEmojiGroup>): List<UnicodeEmojiGroup> =
    groups.map { grp ->
        val deduped = grp.subgroups.groupBy { it.name }.map { it.value.first() }
        grp.copy(subgroups = deduped)
    }*/
