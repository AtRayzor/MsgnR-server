using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using MessageR.Server.Core.Accounts;
using MessengeR.Server.Services.Account;

namespace MessageR.Server.Api.Auth;

public static class ClaimsPrincipalExtensions
{
    extension(ClaimsPrincipal user)
    {
        public string? AccountId =>
            user.GetCustomClaim(JwtRegisteredClaimNames.Sub);

        public string? UserId => user.GetCustomClaim(MessageRClaimTypes.UserId);
        
        public string? ResourceId => user.GetCustomClaim(MessageRClaimTypes.ReferenceId);
        
        public string? ClientId =>
            user
                .Claims
                .SingleOrDefault(c => c.Type == MessageRClaimTypes.InstallationId)
                ?.Value;

        
        public bool IsActive => HasStatus(user, AccountStatus.Active);
        public bool IsSuspended => HasStatus(user, AccountStatus.Suspended);

        public bool IsInRole(UserRole userRole) =>
            user.IsInRole(userRole.ToString());

        public bool IsInAdminRole => user.IsInRole(UserRole.Admin);
        public bool IsInSuperUserRole => user.IsInRole(UserRole.SuperUser);

        public string[] AllRoles =>
            user
                .Claims
                .Where(c => c.Type == ClaimTypes.Role)
                .Select(c => c.Value)
                .ToArray();

        public string? GetCustomClaim(string claimType)
        {
            return user.Claims.SingleOrDefault(c => c.Type == claimType)?.Value;
        }
    }

    private static bool HasStatus(ClaimsPrincipal user, AccountStatus status) =>
        user.HasClaim("acc_status", status.ToString());
}