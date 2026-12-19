package dev.timray.messager.services

/*interface MessageReactionService {
    fun addOrUpdateReaction(messageId: String, reactorId: String, symbol: String)
    fun deleteReaction(messageId: String, reactorId: String)
}

class MessageReactionServiceImpl(
    private val conversationId: String?,
    private val conversationsRepository: ConversationsRepository,
) : MessageReactionService {
    private val _scope = CoroutineScope(Dispatchers.Default)

    override fun addOrUpdateReaction(
        messageId: String,
        reactorId: String,
        symbol: String
    ) {
        if (conversationId == null) {
            Log.w("MessageReactionServiceImpl", "The conversation id is required.")
            return
        }

        _scope.launch {
            val response = conversationsRepository.addOrUpdateMessageReaction(
                AddOrUpdateReactionRequestDto(
                    conversationId = conversationId,
                    messageId = messageId,
                    reactorId = reactorId,
                    symbol = symbol
                )
            )

            when (response) {
                is RepositoryResponse.Error<*, RepositoryError> -> {
                    val errorMessage = when (response.error) {
                        is NetworkError.HttpError -> response.error.message
                        else -> "An unknown error has occurred."
                    }

                    Log.e("MessageReactionServiceImpl", errorMessage)
                }

                is RepositoryResponse.Success<*, *> -> {}
            }

        }
    }

    override fun deleteReaction(messageId: String, reactorId: String) {
        if (conversationId == null) {
            Log.w("MessageReactionServiceImpl", "The conversation id is required.")
            return
        }

        _scope.launch {
            val response = conversationsRepository.deleteMessageReaction(
                DeleteReactionRequestDto(
                    conversationId = conversationId,
                    messageId = messageId,
                    reactorId = reactorId,
                )
            )

            when (response) {
                is RepositoryResponse.Error<*, RepositoryError> -> {
                    val errorMessage = when (response.error) {
                        is NetworkError.HttpError -> response.error.message
                        else -> "An unknown error has occurred."
                    }

                    Log.e("MessageReactionServiceImpl", errorMessage)
                }

                is RepositoryResponse.Success<*, *> -> {}
            }

        }

    }
}*/
