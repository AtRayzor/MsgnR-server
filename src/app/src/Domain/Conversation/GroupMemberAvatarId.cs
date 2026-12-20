using MessageR.Server.Domain.Image;

namespace MessageR.Server.Domain.Conversation;

public readonly record struct GroupMemberAvatarId(Guid Value) : IImageId;
