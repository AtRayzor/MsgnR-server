using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.AddressBook;

public sealed record AddOrUpdateContactCommandPayload(string TargetId);

public sealed partial record AddContactCommand(
    AddOrUpdateContactCommandPayload Payload,
    string AccountId
)
    : BindableContract<AddContactCommand>,
        IContractWithAccountId,
        ICommandContract<AddOrUpdateContactCommandPayload>;
