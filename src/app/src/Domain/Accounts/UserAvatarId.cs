using MsgnR.Server.Domain.Image;

namespace MsgnR.Server.Domain.Accounts;

public readonly record struct UserAvatarId(Guid Value) : IImageId;
