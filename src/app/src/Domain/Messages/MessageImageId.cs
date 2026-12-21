using MsgnR.Server.Domain.Image;

namespace MsgnR.Server.Domain.Messages;

public readonly record struct MessageImageId(Guid Value) : IImageId;
