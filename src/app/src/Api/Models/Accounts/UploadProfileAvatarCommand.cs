using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Accounts;

public sealed record UploadProfileAvatarCommandPayload(
    string FileName,
    string AltText,
    string? Description,
    string Data
);

public sealed record UploadProfileAvatarCommand(
    string AccountId,
    UploadProfileAvatarCommandPayload Payload
) : BindableContract<UploadProfileAvatarCommand>,
    ICommandContract<UploadProfileAvatarCommandPayload>;