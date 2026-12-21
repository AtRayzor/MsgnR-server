using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Accounts;

public sealed record UploadProfileAvatarCommandPayload(
    string FileName,
    string AltText,
    string? Description,
    string Data
);

public sealed record UploadProfileAvatarCommand(
    string AccountId,
    UploadProfileAvatarCommandPayload Payload
)
    : BindableContract<UploadProfileAvatarCommand>,
        ICommandContract<UploadProfileAvatarCommandPayload>;
