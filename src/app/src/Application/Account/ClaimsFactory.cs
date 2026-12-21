using System.Security.Claims;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Domain.Accounts;

namespace MsgnR.Server.Services.Account;

internal static class ClaimsFactory
{
    public static IReadOnlyList<Claim> CreateClaimsList(UserAccount account)
    {
        var claims = new List<Claim>
        {
            new("acc_id", account.Id.ToBase64()),
            new("uid", account.Credentials.Id.ToBase64()),
            new("acc_no", account.AccountNumber.ToString()),
            new("acc_status", account.Credentials.Status.ToString()),
        };

        var roleClaims = account.Credentials.Roles.Select(r => new Claim(
            ClaimTypes.Role,
            r.ToString()
        ));
        claims.AddRange(roleClaims);

        return claims;
    }
}
