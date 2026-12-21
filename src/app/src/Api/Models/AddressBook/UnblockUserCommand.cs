using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.AddressBook;

public readonly record struct UnblockUserCommandPayload(string BlockId);

public sealed record UnblockUserCommand(UnblockUserCommandPayload Payload)
    : BindableContract<UnblockUserCommand>,
        ICommandContract<UnblockUserCommandPayload>;
