using MessageR.Server.Core;
using MessageR.Server.Core.Accounts;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Infrastructure.Db;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Account.Services;
using MessengeR.Server.Services.Result;
using Microsoft.EntityFrameworkCore;

namespace MessageR.Server.Infrastructure.Services;

public class UserDataService(MessageRDbContext dbContext) : IUserDataService
{
    public async ValueTask<UseCaseResult<FetchUserInfoResponseDto>> FetchAsync(UserAccountId id)
    {
        var query = dbContext
            .Accounts.Include(e => e.User)
            .Where(e => e.Id == id.Value)
            .Select(e => new ProjectionModel
            {
                AccountId = e.Id,
                ResourceId = e.PublicId,
                Email = e.User!.Email!,
                DisplayName = e.DisplayName!,
                ActivatedAt = e.ActivatedAt,
                SuspendedAt = e.SuspendedAt,
                EmailConfirmed = e.User!.EmailConfirmed,
                EmailModified = e.User.EmailModified,
            });

        if (await query.SingleOrDefaultAsync() is not { } data)
        {
            return UseCaseResult.Failure<FetchUserInfoResponseDto>(
                "User was not found",
                statusCode: 404
            );
        }

        return UseCaseResult.Success(
            new FetchUserInfoResponseDto(
                UserAccountId.Create(data.AccountId),
                AccountResourceId.Create(data.ResourceId),
                Email.CreateValue(data.Email),
                DisplayName.CreateValue(data.DisplayName),
                Helpers.MapStatus(data),
                Helpers.MapEmailStatus(data)
            )
        );
    }
}

file static class Helpers
{
    public static AccountStatus MapStatus(ProjectionModel model)
    {
        return model switch
        {
            { SuspendedAt: not null } => AccountStatus.Suspended,
            { ActivatedAt: not null } => AccountStatus.Active,
            _ => AccountStatus.Created,
        };
    }

    public static EmailStatus MapEmailStatus(ProjectionModel model)
    {
        return model switch
        {
            { EmailModified: true } => EmailStatus.Modified,
            { EmailConfirmed: true } => EmailStatus.Verified,
            _ => EmailStatus.Unverified,
        };
    }
}

file sealed class ProjectionModel
{
    public Guid AccountId { get; set; }
    public Guid ResourceId { get; set; }
    public required string Email { get; set; }
    public required string DisplayName { get; set; }
    public DateTimeOffset? ActivatedAt { get; set; }
    public DateTimeOffset? SuspendedAt { get; set; }
    public bool EmailModified { get; set; }
    public bool EmailConfirmed { get; set; }
}
