using MsgnR.Server.Domain.Image;

namespace MsgnR.Server.Domain.AddressBook;

public readonly record struct ContactAvatarId(Guid Value) : IImageId;
