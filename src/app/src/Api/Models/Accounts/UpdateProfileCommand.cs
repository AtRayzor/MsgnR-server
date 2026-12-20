using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Accounts;

public record UpdateProfileCommandBody(
    string? GivenName,
    string? FamilyName,
    string? DisplayName,
    string? Birthdate,
    string? PhoneNumber
);

public record UpdateProfileCommand(
    string AccountId,
    UpdateProfileCommandBody Payload
) : BindableContract<UpdateProfileCommand>,
    ICommandContract<UpdateProfileCommandBody>, IContractWithAccountId;