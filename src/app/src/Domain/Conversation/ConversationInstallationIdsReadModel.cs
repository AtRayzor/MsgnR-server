using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.Installation;

namespace MsgnR.Server.Domain.Conversation;

public sealed record ConversationInstallationIdsReadModel(
    ConversationId Id,
    AppInstallationClientId[] InstallationIds
) : IReadModel<ConversationId>;
