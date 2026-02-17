namespace MessageR.Server.Api.Models.Conversations;

public sealed record CreateConversationEndpointRequestBody(
    string OwnerId,
    string[] InitialMemberIds,
    string? GroupName = null
);

public sealed partial record CreateConversationEndpointRequestModel(
    string AccountId,
    bool Notify,
    CreateConversationEndpointRequestBody Body
);

public sealed record CreateConversationEndpointResponseModel(string Id, string GroupId);
