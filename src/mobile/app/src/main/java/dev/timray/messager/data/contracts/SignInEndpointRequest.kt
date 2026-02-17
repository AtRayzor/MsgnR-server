package dev.timray.messager.data.contracts

import dev.timray.messager.domains.accounts.AuthStage

data class SignInEndpointRequest(
    val stage: String,
    val email: String?,
    val password: String?,
)

/*
public sealed record SignInEndpointRequestModel(
    AuthStage Stage,
    string? Email = null,
    string? Password = null
);

* */