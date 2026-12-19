using MessageR.Server.Domain.Image;

namespace MessageR.Server.Domain.AddressBook;

public readonly record struct ContactAvatarId(Guid Value) : IImageId;