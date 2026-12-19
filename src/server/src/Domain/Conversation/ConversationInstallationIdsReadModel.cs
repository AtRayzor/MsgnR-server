using MessageR.Server.Domain.Accounts;

namespace MessageR.Server.Domain.Conversation;

public sealed record ConversationInstallationIdsReadModel(
    ConversationId Id,
    AppInstallationClientId[] InstallationIds
) : IReadModel<ConversationId>;