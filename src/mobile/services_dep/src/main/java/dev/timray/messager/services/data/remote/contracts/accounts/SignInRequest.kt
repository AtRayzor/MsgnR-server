package dev.timray.messager.services.data.remote.contracts.accounts

sealed interface SignInRequestPayload {
    val email: String

    data class IdentityStage(
        override val email: String,
    ) : SignInRequestPayload

    data class CredentialsStage(
        override val email: String,
        val password: String,
    ) : SignInRequestPayload
}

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
