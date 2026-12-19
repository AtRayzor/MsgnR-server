package dev.timray.messager.services.state

/*@Singleton
internal class EntryActionRunner @Inject constructor(
    controllers: Map<String, @JvmSuppressWildcards Controller>,
) {
    private val syncController = controllers["sync"]
    private val tokenRefreshController = controllers["tokenRefresh"]
    private val serverCheckController = controllers["serverCheck"]
    private val userInfoListenerController = controllers["userInfoListener"]

    suspend fun run(actions: List<AccountStateEntryAction>) {
        actions
            .sortedBy { it.index }
            .forEach { dispatchAction(it) }
    }

    suspend fun dispatchAction(action: AccountStateEntryAction) {
        when (action) {
            AccountStateEntryAction.StartDataSync -> syncController?.start()
            AccountStateEntryAction.StartRefreshingTokens -> tokenRefreshController?.start()
            AccountStateEntryAction.StartServerChecks -> serverCheckController?.start()
            AccountStateEntryAction.StartUserInfoListener -> userInfoListenerController?.stop()
        }
    }
}*/
