using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Models.Accounts;

public sealed record SignInEndpointRequestModel(
    AuthStage Stage,
    string? Email = null,
    string? Password = null
);
