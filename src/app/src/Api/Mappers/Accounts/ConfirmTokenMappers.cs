using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account;
using MessengeR.Server.Services.Account.DTOs;

namespace MessageR.Server.Api.Mappers.Accounts;

public static class ConfirmTokenMappers
{
    extension(ConfirmTokenRequest model)
    {
        public ConfirmTokenRequestDto ToDto()
        {
            return model.Params switch
            {
                ConfirmTokenRequestParams.ResetPassword resetPassword => new ResetPassword(
                    AppInstallationClientId.CreateValue(resetPassword.ClientId),
                    resetPassword.Code,
                    Email.CreateValue(resetPassword.Email)
                ),
                ConfirmTokenRequestParams.VerifyAccount verifyAccount => new VerifyAccount(
                    AppInstallationClientId.CreateValue(verifyAccount.ClientId),
                    verifyAccount.Code,
                    Email.CreateValue(verifyAccount.Email),
                    MapReason(verifyAccount.Reason)
                ),
            };
        }
    }

    private static AccountVerificationRequiredNotificationReason MapReason(string input) =>
        input switch
        {
            nameof(AccountVerificationRequiredNotificationReason.NeverVerified) =>
                AccountVerificationRequiredNotificationReason.NeverVerified,
            nameof(AccountVerificationRequiredNotificationReason.Modified) =>
                AccountVerificationRequiredNotificationReason.Modified,
            _ => throw new ArgumentOutOfRangeException(),
        };
}
