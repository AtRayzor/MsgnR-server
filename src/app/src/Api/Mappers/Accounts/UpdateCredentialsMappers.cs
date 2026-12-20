using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;

namespace MessageR.Server.Api.Mappers.Accounts;

public static class UpdateCredentialsMappers
{
    extension(UpdateCredentialsCommand model)
    {
        public UpdateCredentialsRequestDto ToDto() =>
            new(
                CredentialsId: UserCredentialsId.FromBase64(model.UserId),
                Email: Email.CreateValue(model.Payload.Email),
                Password: Password.CreateValue(model.Payload.Password),
                RepeatedPassword: Password.CreateValue(model.Payload.RepeatedPassword)
            );
    }
}
