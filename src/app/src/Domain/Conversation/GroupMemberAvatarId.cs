using MsgnR.Server.Domain.Image;

namespace MsgnR.Server.Domain.Conversation;

public readonly record struct GroupMemberAvatarId(Guid Value) : IImageId;
