using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Accounts;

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
