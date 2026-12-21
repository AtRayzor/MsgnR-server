using MsgnR.Server.Api.Models.Accounts;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Account;
using MsgnR.Server.Services.Account.DTOs;

namespace MsgnR.Server.Api.Mappers.Accounts;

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
