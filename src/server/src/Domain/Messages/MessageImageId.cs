using MessageR.Server.Domain.Image;

namespace MessageR.Server.Domain.Messages;

public readonly record struct MessageImageId(Guid Value) : IImageId;