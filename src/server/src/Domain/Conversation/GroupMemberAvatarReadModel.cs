using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Image;

namespace MessageR.Server.Domain.Conversation;

public record GroupMemberAvatarReadModel(
    GroupMemberAvatarId Id,
    FileHandle FileHandle,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
) : ImageReadModelBase<GroupMemberAvatarId>(
    Id,
    FileHandle,
    Url,
    AltText,
    Description
);