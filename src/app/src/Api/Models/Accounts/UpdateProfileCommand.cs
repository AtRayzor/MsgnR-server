using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Accounts;

public record UpdateProfileCommandBody(
    string? GivenName,
    string? FamilyName,
    string? DisplayName,
    string? Birthdate,
    string? PhoneNumber
);

public record UpdateProfileCommand(string AccountId, UpdateProfileCommandBody Payload)
    : BindableContract<UpdateProfileCommand>,
        ICommandContract<UpdateProfileCommandBody>,
        IContractWithAccountId;
