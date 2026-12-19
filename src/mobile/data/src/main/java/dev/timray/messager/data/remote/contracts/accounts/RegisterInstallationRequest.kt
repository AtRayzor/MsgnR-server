package dev.timray.messager.services.data.remote.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class RegisterInstallationRequestParams(
    val fid: String,
)

@Serializable
data class RegisterInstallationRequest(
    val params: dev.timray.messager.services.data.remote.contracts.accounts.RegisterInstallationRequestParams,
)

/*
public readonly record struct RegisterInstallationRequestParams(
    string Fid
);

public sealed record RegisterInstallationRequest(
    string AccountId,
    RegisterInstallationRequestParams Params
) : IContractWithAccountId, IContractWithParams<RegisterInstallationRequestParams>;

 */
