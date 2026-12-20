using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.AddressBook;

public readonly record struct UnblockUserCommandPayload(string BlockId);

public sealed record UnblockUserCommand(UnblockUserCommandPayload Payload) : 
    BindableContract<UnblockUserCommand>,
    ICommandContract<UnblockUserCommandPayload>;