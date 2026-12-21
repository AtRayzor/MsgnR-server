using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Image;

namespace MsgnR.Server.Domain.Conversation;

public record GroupMemberAvatarReadModel(
    GroupMemberAvatarId Id,
    FileHandle FileHandle,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
) : ImageReadModelBase<GroupMemberAvatarId>(Id, FileHandle, Url, AltText, Description);
