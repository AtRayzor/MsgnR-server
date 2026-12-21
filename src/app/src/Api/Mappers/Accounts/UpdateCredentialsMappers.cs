using MsgnR.Server.Api.Models.Accounts;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Account.DTOs;

namespace MsgnR.Server.Api.Mappers.Accounts;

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
