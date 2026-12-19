using MessageR.Server.Core;
using MessageR.Server.Core.Accounts;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.AddressBook;
using MessageR.Server.Infrastructure.Db;
using MessageR.Server.Infrastructure.Extensions.Upsert;
using Microsoft.EntityFrameworkCore;

namespace MessageR.Server.Infrastructure.Repositories;

public class UserAccountRepository(MessageRDbContext dbContext) : IUserAccountRepository
{
    public ValueTask<UserAccount?> GetAsync(UserAccountId id)
    {
        var query = dbContext.Accounts.Include(e => e.User).Where(e => e.Id == id.Value);

        return GetCoreAsync(query);
    }

    public ValueTask<UserAccount?> GetByEmailAsync(Email email)
    {
        var query = dbContext
            .Accounts.Include(e => e.User)
            .Where(e => e.User!.Email == email.Value);

        return GetCoreAsync(query);
    }

    public async ValueTask StoreAsync(UserAccount aggregateRoot)
    {
        aggregateRoot.ValidateAccountData();

        var data = await dbContext
            .Accounts.Where(e => e.Id == aggregateRoot.Id.Value)
            .Select(e => new
            {
                TimeData = new AccountTimeData
                {
                    ActivatedAt = e.ActivatedAt,
                    CreatedAt = e.CreatedAt,
                    UpdatedAt = e.UpdatedAt,
                    SuspendedAt = e.SuspendedAt,
                },
                RefreshTokens = e.RefreshTokens,
            })
            .SingleOrDefaultAsync();
        var timeData = data?.TimeData;

        var account = new Account
        {
            Id = aggregateRoot.Id.Value,
            PublicId = aggregateRoot.ResourceId.Value,
            AccountNumber = (long)aggregateRoot.AccountNumber,
            AddressBookId = aggregateRoot.AddressBookId.Value,
            UserId = aggregateRoot.Credentials.Id.Value,
            ProfileId = aggregateRoot.Profile?.Id.Value,
            GivenName = aggregateRoot.Profile?.Name.GivenName,
            FamilyName = aggregateRoot.Profile?.Name.FamilyName,
            DisplayName = aggregateRoot.Profile?.DisplayName.Value,
            Birthdate = aggregateRoot.Profile?.Birthdate.Value,
            PhoneNumber = aggregateRoot.Profile?.PhoneNumber?.Normalized,
            Preferrences = aggregateRoot.DecodePreferences(),
            FallbackColor = aggregateRoot.FallbackColor.Value,
        };

        switch (aggregateRoot.Credentials.Status)
        {
            case AccountStatus.Active:
            {
                account.ActivatedAt = timeData?.ActivatedAt ?? DateTimeOffset.UtcNow;
                account.SuspendedAt = null;
                break;
            }
            case AccountStatus.Suspended:
            {
                account.SuspendedAt = timeData?.SuspendedAt ?? DateTimeOffset.UtcNow;
                break;
            }
        }

        if (
            aggregateRoot.RefreshToken is
            {
                Id.Value: var tokenId,
                Token.Value: { } tokenValue,
                IsRevoked: var isRevoked,
                WasUsed: var wasUsed,
                Expiration: var expiresAt,
                Issued: var issuedAt
            }
        )
        {
            var refreshToken = new RefreshToken
            {
                Id = tokenId,
                AccountId = aggregateRoot.Id.Value,
                Token = tokenValue,
                RevokedAt = isRevoked ? DateTimeOffset.UtcNow : null,
                IssuedAt = ((DateTimeOffset)issuedAt).ToUniversalTime(),
                ExpiresAt = ((DateTimeOffset)expiresAt).ToUniversalTime(),
                UsedAt = wasUsed ? DateTimeOffset.UtcNow : null,
            };

            await dbContext.RefreshTokens.AddOrUpdateAsync(refreshToken, options =>
                options
                    .ExcludeFromAdd(e => new { e.RevokedAt, e.UsedAt })
                    .ExcludeFromUpdate(e => new
                    {
                        e.Id,
                        e.AccountId,
                        e.Token,
                        e.IssuedAt,
                        e.ExpiresAt,
                    })
            );

            if (aggregateRoot.HasProfile && aggregateRoot.Profile.AvatarPhoto is { } imageModel)
            {
                var image = new Image
                {
                    Id = imageModel.Id.Value,
                    AccountId = aggregateRoot.Id.Value,
                    FileName = imageModel.FileHandle.Name,
                    Extension = imageModel.FileHandle.Extension,
                    AltText = imageModel.AltText.Value,
                    Url = imageModel.Url.Value,
                    Description = imageModel.Description.Value,
                    MimeType = imageModel.FileHandle.GetMimeType().Value,
                };

                await dbContext.Images.AddOrUpdateAsync(image, options =>
                    options
                        .ExcludeFromAdd(e => new { e.CreatedAt, e.UpdatedAt })
                        .ExcludeFromUpdate(e => new
                        {
                            e.Id,
                            e.AccountId,
                            e.UpdatedAt,
                            e.CreatedAt,
                        })
                );
            }
        }

        await dbContext.Accounts.AddOrUpdateAsync(account, options =>
            options
                .ExcludeFromAdd(e => new
                {
                    e.AccountNumber,
                    e.CreatedAt,
                    e.UpdatedAt,
                    e.SuspendedAt,
                })
                .ExcludeFromUpdate(e => new
                {
                    e.CreatedAt,
                    e.UpdatedAt,
                    e.Id,
                    e.UserId,
                    e.AccountNumber,
                })
        );
    }

    public async ValueTask DeleteAsync(UserAccountId id)
    {
        await dbContext.Accounts.Where(e => e.Id == id.Value).ExecuteDeleteAsync();
    }

    private async ValueTask<UserAccount?> GetCoreAsync(IQueryable<Account> queryable)
    {
        if (
            await queryable
                .Select(e => new
                {
                    e.Id,
                    e.PublicId,
                    e.AddressBookId,
                    e.AccountNumber,
                    e.ActivatedAt,
                    e.SuspendedAt,
                    UserId = e.User!.Id,
                    e.User.Email,
                    e.User.EmailConfirmed,
                    e.User.EmailModified,
                    e.RefreshTokens,
                    e.RegisteredInstallations,
                    e.ProfileId,
                    e.GivenName,
                    e.FamilyName,
                    e.Birthdate,
                    e.DisplayName,
                    e.PhoneNumber,
                    e.FallbackColor,
                })
                .SingleOrDefaultAsync()
            is not {
                Id: var id,
                PublicId: var resourceId,
                AddressBookId: var addressBookId,
                AccountNumber: > 0 and var accountNumber,
                ActivatedAt: var activatedAt,
                SuspendedAt: var suspendedAt,
                UserId: var userId,
                Email: { } email,
                EmailConfirmed: var emailConfirmed,
                EmailModified: var emailModified,
                RefreshTokens: var refreshTokens,
                FallbackColor: { } fallbackColor,
                RegisteredInstallations: var registeredInstallations,
            } account
        )
        {
            return null;
        }

        var emailValue = Email.CreateValue(email);

        var credentials = new UserCredentials(
            UserCredentialsId.Create(userId),
            [],
            emailValue,
            DetermineAccountStatus(activatedAt?.DateTime, suspendedAt?.DateTime),
            DetermineEmailStatus(emailConfirmed, emailModified)
        );

        var accountId = UserAccountId.Create(id);
        var aggRoot = UserAccount.Create(
            accountId,
            AccountResourceId.Create(resourceId),
            AddressBookId.Create(addressBookId),
            (ulong)accountNumber,
            credentials,
            FallbackColor.CreateValue(fallbackColor),
            installations: registeredInstallations.Select(ri => new UserAppInstallation(
                AppInstallationId.Create(ri.Id),
                AppInstallationClientId.CreateValue(ri.InstallationId)
            ))
        );

        if (
            account is
            {
                ProfileId: { } profileId,
                GivenName: { } givenName,
                FamilyName: { } familyName,
                Birthdate: { } birthdate,
                DisplayName: { } displayName,
                PhoneNumber: var phoneNumber,
            }
        )
        {
            var profile = new UserProfile(
                UserProfileId.Create(profileId),
                AccountUserId.Create(userId),
                emailValue,
                new Name(givenName, familyName),
                DisplayName.CreateValue(displayName),
                new Birthdate(birthdate),
                PhoneNumber: PhoneNumber.CreateOrNull(phoneNumber)
            );

            aggRoot.SetUserProfile(profile);
        }

        if (
            refreshTokens
                .OrderBy(t => t.ExpiresAt)
                .LastOrDefault(t => t.AccountId == aggRoot.Id.Value) is
            {
                Id: var tokenId,
                Token: { } token,
                ExpiresAt: var expiresAt,
                IssuedAt: var issuedAt,
                UsedAt: var usedAt,
                RevokedAt: var revokedAt
            }
        )
        {
            aggRoot.SetRefreshToken(
                tokenId,
                token,
                expiresAt.DateTime,
                issuedAt.DateTime,
                usedAt?.DateTime is not null,
                revokedAt?.DateTime is not null
            );
        }

        return aggRoot;
    }

    private EmailStatus DetermineEmailStatus(bool emailConfirmed, bool emailModified)
    {
        if (emailConfirmed)
            return EmailStatus.Verified;
        return emailModified ? EmailStatus.Modified : EmailStatus.Unverified;
    }

    private AccountStatus DetermineAccountStatus(DateTime? activatedAt, DateTime? suspendedAt)
    {
        if (activatedAt is not null)
            return AccountStatus.Active;
        return suspendedAt is not null ? AccountStatus.Suspended : AccountStatus.Created;
    }
}

file sealed class AccountTimeData
{
    public DateTimeOffset? ActivatedAt { get; set; }
    public DateTimeOffset? SuspendedAt { get; set; }
    public DateTimeOffset CreatedAt { get; set; }
    public DateTimeOffset? UpdatedAt { get; set; }
}
