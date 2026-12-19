using MessageR.Server.Domain.Image;

namespace MessageR.Server.Domain.Accounts;

public readonly record struct UserAvatarId(Guid Value) : IImageId;