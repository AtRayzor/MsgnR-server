namespace MessageR.Server.Api.Models.Accounts;

public record RegisterEndpointRequestModel(
    AuthStage Stage,
    string? Email = null,
    string? Password = null,
    string? RepeatedPassword = null
);
