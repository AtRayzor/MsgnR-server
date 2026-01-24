using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Values;
using MessengeR.Server.Services.Account;
using MessengeR.Server.Services.Account.DTOs;

namespace MessageR.Server.Api.Mappers.Accounts;

public static class ConfirmTokenMappers
{
    extension(ConfirmTokenEndpointModel model)
    {
        public ConfirmTokenRequestDto? ToDto()
        {
            return ParseKind(model.Kind) is { } kind
                ? new ConfirmTokenRequestDto(kind, Email.CreateValue(model.Email), model.Code)
                : null;
        }
    }

    private static AccountEmailMessageKind? ParseKind(string input) =>
        input switch
        {
            "verification" => AccountEmailMessageKind.Verification,
            "password-reset" => AccountEmailMessageKind.PasswordReset,
            _ => null,
        };
}
