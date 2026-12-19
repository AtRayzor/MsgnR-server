using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Media.DTOs;

namespace MessageR.Server.Api.Mappers.Accounts;

public static class SetProfileAvatarMappers
{
    extension(UploadProfileAvatarCommand model)
    {
        public SetProfileAvatarRequestDto ToDto() =>
            new(
                UserAccountId.FromBase64(model.AccountId),
                new NewImageDto(
                    FileHandle.Parse(model.Payload.FileName),
                    AltText.CreateValue(model.Payload.AltText),
                    DescriptionText.CreateValueOrNull(model.Payload.Description),
                    ImageData.FromString(model.Payload.Data)
                )
            );
    }
}
