package dev.timray.messager.services.remote.network.notification

import com.auth0.jwt.JWT
import dev.timray.messager.services.remote.data.dtos.accounts.DtoUpdatedEmailStatus
import dev.timray.messager.services.remote.data.dtos.accounts.UpdateEmailVerificationStatusDto
import dev.timray.messager.services.remote.data.dtos.notification.DtoTokenKind
import dev.timray.messager.services.remote.data.dtos.notification.TokenVerificationNotificationDto
import dev.timray.messager.services.remote.data.repositories.RemoteAccountRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.timray.messager.services.state.AccountEvent
import dev.timray.messager.services.state.AppEventPublisher
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<NotificationRequestHandler>())
class TokenVerificationNotificationHandler(
    private val accountRepository: RemoteAccountRepository,
    private val publisher: AppEventPublisher,
) : TypedNotificationHandler<TokenVerificationNotificationDto>() {
    override suspend fun handle(request: TokenVerificationNotificationDto) {
        when (request) {
            is TokenVerificationNotificationDto.Failure -> {
                when (request.tokenKind) {
                    DtoTokenKind.ACCOUNT_VERIFICATION -> {
                        publisher.publish(AccountEvent.NewUserEmailConfirmationFailed)
                    }

                    DtoTokenKind.PASSWORD_RESET -> {
                        TODO()
                    }
                }
            }

            is TokenVerificationNotificationDto.Success -> {
                when (request.tokenKind) {
                    DtoTokenKind.ACCOUNT_VERIFICATION -> {
                        getShortLivedTokenClaims(request.accessToken)
                            ?.also { shortLivedTokenClaims ->
                                val dto =
                                    UpdateEmailVerificationStatusDto(
                                        email = shortLivedTokenClaims.email,
                                        staus = DtoUpdatedEmailStatus.VERIFIED,
                                        accessToken = request.accessToken,
                                    )

                                when (accountRepository.updateEmailVerificationStatus(dto)) {
                                    is RepositoryResponse.Error -> {
                                        publisher.publish(AccountEvent.NewUserEmailConfirmationFailed)
                                    }

                                    is RepositoryResponse.Success -> {
                                        publisher.publish(AccountEvent.NewUserEmailConfirmed)
                                    }
                                }
                            }.also { shortLivedTokenClaims ->
                                if (shortLivedTokenClaims == null) {
                                    publisher.publish(AccountEvent.NewUserEmailConfirmationFailed)
                                }
                            }
                    }

                    DtoTokenKind.PASSWORD_RESET -> {
                        TODO()
                    }
                }
            }
        }
    }
}

private data class ShortLivedTokenClaims(
    val email: String,
    val clientId: String,
)

private fun getShortLivedTokenClaims(token: String): ShortLivedTokenClaims? =
    JWT.decode(token).let { jwt ->
        val email = jwt.getClaim("email").asString() ?: return@let null
        val clientId = jwt.getClaim("inst_id").asString() ?: return@let null

        ShortLivedTokenClaims(
            email = email,
            clientId = clientId,
        )
    }
