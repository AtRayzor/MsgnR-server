package dev.timray.messager.services.auth

import dev.timray.messager.services.account.AuthenticationTokens
import dev.timray.messager.services.account.AuthenticationTokensStore
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.filterIsInstance
import kotlin.time.Duration.Companion.seconds

enum class SignOutResult {
    SUCCESS,
    FAILURE,
}

@Inject
class SignOutService(
    private val tokensStore: AuthenticationTokensStore,
) {
    suspend fun signOut(): SignOutResult {
        tokensStore.clear()

        return tokensStore.authTokensFlow
            .filterIsInstance<AuthenticationTokens.None>()
            .waitForFirstOrElse(timeout = 1.seconds, fallback = { SignOutResult.FAILURE }) { SignOutResult.SUCCESS }
    }
}
