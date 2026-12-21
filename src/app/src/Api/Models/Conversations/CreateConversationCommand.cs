using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Conversations;

public sealed record CreateConversationCommandPayload(
    string OwnerId,
    string ConversationId,
    string GroupId,
    long ResourceCreatedAt,
    string[] InitialMemberIds,
    string? GroupName = null
);

public readonly record struct CreateConversationCommandParams(bool Notify = true);

public sealed record CreateConversationCommand(
    string ResourceId,
    CreateConversationCommandParams Params,
    CreateConversationCommandPayload Payload
)
    : BindableContract<CreateConversationCommand>,
        IContractWithResourceId,
        IContractWithParams<CreateConversationCommandParams>,
        ICommandContract<CreateConversationCommandPayload>;
