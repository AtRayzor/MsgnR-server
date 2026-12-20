using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.AddressBook;

public readonly record struct BlockUserCommandPayload(string TargetId);

public sealed record BlockUserCommand(BlockUserCommandPayload Payload) :
    BindableContract<BlockUserCommand>,
    ICommandContract<BlockUserCommandPayload>;