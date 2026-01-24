using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Values;
using MessengeR.Server.Services.Account.DTOs;

namespace MessageR.Server.Api.Mappers.Accounts;

public static class RegistrationMappers
{
    extension(RegisterEndpointRequestModel endpointModel)
    {
        public RegisterRequestDto ToDto()
        {
            if (
                endpointModel
                is not {
                    Email: { } email,
                    Password: { } password,
                    RepeatedPassword: { } repeatedPassword
                }
            )
            {
                throw new ArgumentException();
            }

            return new RegisterRequestDto(
                Email.CreateValue(email),
                Password.CreateValue(password),
                Password.CreateValue(repeatedPassword)
            );
        }
    }
}
