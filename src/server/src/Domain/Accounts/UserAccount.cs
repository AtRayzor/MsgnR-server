using System.Diagnostics.CodeAnalysis;
using MessageR.Server.Core;
using MessageR.Server.Core.Accounts;
using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Accounts;

public sealed class UserAccount : AggregateRoot<UserAccountId>
{
    private UserAccount(UserAccountId id)
        : base(id) { }

    public AccountResourceId ResourceId { get; private init; }
    public ulong AccountNumber { get; private init; }

    public UserProfile? Profile { get; private set; }

    public UserCredentials Credentials { get; private set; }

    public UserSecurityToken? RefreshToken { get; private set; }

    [MemberNotNullWhen(true, nameof(Profile))]
    public bool HasProfile => Profile is not null;

    public static UserAccount Create(
        UserAccountId id,
        AccountResourceId resourceId,
        ulong accountNumber,
        UserCredentials credentials,
        UserSecurityToken? refreshToken = null
    ) =>
        new(id)
        {
            ResourceId = resourceId,
            AccountNumber = accountNumber,
            Credentials = credentials,
            RefreshToken = refreshToken,
        };

    public static UserAccount Create(
        UserAccountId id,
        AccountResourceId resourceId,
        ulong accountNumber,
        UserCredentials credentials,
        UserProfile userProfile,
        UserSecurityToken? refreshToken = null
    ) =>
        new(id)
        {
            ResourceId = resourceId,
            AccountNumber = accountNumber,
            Credentials = credentials,
            Profile = userProfile,
            RefreshToken = refreshToken,
        };

    public static UserAccount New(UserCredentials credentials) =>
        Create(UserAccountId.New(), AccountResourceId.New(), 0, credentials);

    public static UserAccount New(UserCredentials credentials, UserProfile userProfile) =>
        Create(UserAccountId.New(), AccountResourceId.New(), 0, credentials, userProfile);

    public void UpdateStatuses(AccountStatus status, EmailStatus emailStatus)
    {
        VerifyStatusTransition(status, emailStatus);

        Credentials = Credentials with { Status = status };
    }

    public void UpdateAccountStatus(AccountStatus status) =>
        UpdateStatuses(status, Credentials.EmailStatus);

    public void UpdateEmailStatus(EmailStatus emailStatus) =>
        UpdateStatuses(Credentials.Status, emailStatus);

    public void AddRole(UserRole role)
    {
        if (Credentials.Roles.Contains(role))
        {
            return;
        }

        Credentials = Credentials with { Roles = [.. Credentials.Roles, role] };
    }

    public void AddRole(string role)
    {
        if (MapRole(role) is not { } mappedRole)
        {
            throw new ArgumentException();
        }

        AddRole(mappedRole);
    }

    private UserRole? MapRole(string role) =>
        role switch
        {
            nameof(UserRole.SuperUser) or "superuser" => UserRole.SuperUser,
            nameof(UserRole.Admin) or "admin" => UserRole.Admin,
            nameof(UserRole.Customer) or "customer" => UserRole.Customer,
        };

    public void SetUserProfile(UserProfile profile)
    {
        Profile = profile;
    }

    public void NewProfile(
        AccountUserId userId,
        Email email,
        Name name,
        DisplayName displayName,
        Birthdate birthdate,
        PhoneNumber? phoneNumber
    )
    {
        if (Profile is not null)
        {
            throw new ArgumentException();
        }

        Profile = new UserProfile(
            UserProfileId.New(),
            userId,
            email,
            name,
            displayName,
            birthdate,
            phoneNumber
        );

        Credentials = Credentials with { Status = AccountStatus.Active };
    }

    public void SetRefreshToken(
        Guid id,
        string token,
        DateTime expiration,
        DateTime issued,
        bool wasUsed = false,
        bool isRevoked = false
    ) =>
        SetRefreshToken(
            UserSecurityTokenId.Create(id),
            token,
            expiration,
            issued,
            wasUsed,
            isRevoked
        );

    public void SetRefreshToken(
        UserSecurityTokenId id,
        string token,
        DateTime expiration,
        DateTime issued,
        bool wasUsed = false,
        bool isRevoked = false
    )
    {
        RefreshToken = new UserSecurityToken(
            id,
            SecurityToken.CreateValue(token),
            expiration,
            issued,
            wasUsed,
            isRevoked
        );
    }

    public void MarkRefreshTokenUsed()
    {
        if (RefreshToken is null)
        {
            return;
        }

        RefreshToken = RefreshToken with { WasUsed = true };
    }

    public void RevokeCurrentRefreshToken()
    {
        if (RefreshToken is null)
        {
            return;
        }

        RefreshToken = RefreshToken with { IsRevoked = true };
    }

    public bool TryGetRefreshToken(
        out UserSecurityTokenId id,
        out SecurityToken token,
        out DateTime expiration
    )
    {
        id = default;
        token = default;
        expiration = default;

        if (
            RefreshToken
            is not {
                Id: var tokenId,
                Token: { Value: not null } tokenValue,
                Expiration: var expirationTime
            }
        )
        {
            return false;
        }

        id = tokenId;
        token = tokenValue;
        expiration = expirationTime;

        return true;
    }

    public bool VerifyRefreshToken(UserSecurityTokenId id, UserAccountId accountId)
    {
        return Id == accountId
            && RefreshToken
                is { WasUsed: false, IsRevoked: false, IsExpired: false, Id: var tokenId }
            && tokenId == id;
    }

    private void VerifyStatusTransition(AccountStatus accountStatus, EmailStatus emailStatus)
    {
        var currentStatus = (Credentials.Status, Credentials.EmailStatus);

        switch (accountStatus, emailStatus)
        {
            case (AccountStatus.Created, EmailStatus.Unverified):
                break;
            case (AccountStatus.Created, EmailStatus.Verified):
            {
                if (
                    currentStatus
                    is not (

                        (AccountStatus.Created, EmailStatus.Verified)
                        or
                        (AccountStatus.Created, EmailStatus.Unverified)
                    )
                )
                {
                    throw new ArgumentException();
                }
                break;
            }
            case (AccountStatus.Active, EmailStatus.Verified):
            {
                if (
                    currentStatus
                    is not (

                        (AccountStatus.Active, EmailStatus.Verified)
                        or
                        (AccountStatus.Created, EmailStatus.Verified)
                        or
                        (AccountStatus.Active, EmailStatus.Modified)
                        or
                        (AccountStatus.Suspended, EmailStatus.Verified)
                    )
                )
                {
                    throw new ArgumentException();
                }
                break;
            }
            case (AccountStatus.Active, EmailStatus.Modified):
            {
                if (
                    currentStatus
                    is not (

                        (AccountStatus.Active, EmailStatus.Modified)
                        or
                        (AccountStatus.Active, EmailStatus.Verified)
                        or
                        (AccountStatus.Active, EmailStatus.Modified)
                        or
                        (AccountStatus.Suspended, EmailStatus.Verified)
                    )
                )
                {
                    throw new ArgumentException();
                }
                break;
            }
            case (AccountStatus.Suspended, EmailStatus.Verified):
            {
                if (
                    currentStatus
                    is not (

                        (AccountStatus.Suspended, EmailStatus.Verified)
                        or
                        (AccountStatus.Active, EmailStatus.Verified)
                    )
                )
                {
                    throw new ArgumentException();
                }
                break;
            }
            case (AccountStatus.Suspended, EmailStatus.Modified):
            {
                if (
                    currentStatus
                    is not (

                        (AccountStatus.Suspended, EmailStatus.Modified)
                        or
                        (AccountStatus.Active, EmailStatus.Modified)
                    )
                )
                {
                    throw new ArgumentException();
                }
                break;
            }
            default:
                throw new ArgumentOutOfRangeException();
        }
    }
}
