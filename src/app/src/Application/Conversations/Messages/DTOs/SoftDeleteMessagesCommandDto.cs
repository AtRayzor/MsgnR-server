using MessageR.Server.Domain.Messages;

namespace MessengeR.Server.Services.Conversations.Messages.DTOs;

public sealed record SoftDeleteMessagesSubCommandDto(
    MessageId Id,
    DateTimeOffset SoftDeletedAt
);

public sealed record SoftDeleteMessagesCommandDto(
    IEnumerable<SoftDeleteMessagesSubCommandDto> SubCommands
) : IUseCaseCommand;