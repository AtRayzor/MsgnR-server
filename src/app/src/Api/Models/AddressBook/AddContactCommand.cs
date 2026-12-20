using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.AddressBook;

public sealed record AddOrUpdateContactCommandPayload(string TargetId);

public sealed partial record AddContactCommand(
    AddOrUpdateContactCommandPayload Payload,
    string AccountId
) :
    BindableContract<AddContactCommand>,
    IContractWithAccountId,
    ICommandContract<AddOrUpdateContactCommandPayload>;