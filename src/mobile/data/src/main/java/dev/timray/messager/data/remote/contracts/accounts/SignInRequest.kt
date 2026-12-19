package dev.timray.messager.services.data.remote.contracts.accounts

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface SignInRequestPayload {
    val email: String

    @Serializable
    @SerialName("IdentityStage")
    data class IdentityStage(
        override val email: String,
    ) : SignInRequestPayload

    @Serializable
    @SerialName("CredentialsStage")
    data class CredentialsStage(
        override val email: String,
        val password: String,
    ) : SignInRequestPayload
}

@Serializable
data class SignInRequest(
    val payload: SignInRequestPayload,
)

/*
public closed record SignInRequest(SignInRequestPayload Payload) :
    ICommandContract<SignInRequestPayload>;

public closed record SignInRequestPayload
{
    public sealed record IdentityStage(string Email) : SignInRequestPayload;

    public sealed record PasswordStage(string Email ,string Password): SignInRequestPayload;
}

 */
