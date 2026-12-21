using MsgnR.Server.Api.Models.Accounts;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Account.DTOs;
using MsgnR.Server.Services.Media.DTOs;

namespace MsgnR.Server.Api.Mappers.Accounts;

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
