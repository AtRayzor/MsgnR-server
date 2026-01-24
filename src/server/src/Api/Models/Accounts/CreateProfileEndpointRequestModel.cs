using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Models.Accounts;

public record CreateProfileEndpointRequestBody(
    string? GivenName,
    string? FamilyName,
    string? DisplayName,
    string? PhoneNumber,
    string? Birthdate
);

public sealed partial record CreateProfileEndpointRequestModel(
    string AccountId,
    CreateProfileEndpointRequestBody? Body
);
