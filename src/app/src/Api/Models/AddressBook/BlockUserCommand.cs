using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.AddressBook;

public readonly record struct BlockUserCommandPayload(string TargetId);

public sealed record BlockUserCommand(BlockUserCommandPayload Payload)
    : BindableContract<BlockUserCommand>,
        ICommandContract<BlockUserCommandPayload>;
