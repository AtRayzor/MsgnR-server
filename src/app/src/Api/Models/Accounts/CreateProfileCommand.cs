using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Accounts;

public record CreateProfileCommandPayload(
    string ProfileId,
    string GivenName,
    string FamilyName,
    string DisplayName,
    string? PhoneNumber,
    string Birthdate
);

public sealed record CreateProfileCommand(CreateProfileCommandPayload Payload, string AccountId)
    : BindableContract<CreateProfileCommand>,
        IContractWithAccountId,
        ICommandContract<CreateProfileCommandPayload>;
