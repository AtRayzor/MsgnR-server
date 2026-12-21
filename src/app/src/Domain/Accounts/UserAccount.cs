using System.Diagnostics.CodeAnalysis;
using System.Runtime.InteropServices;
using MsgnR.Server.Core.Accounts;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.AddressBook;
using MsgnR.Server.Domain.Installation;

namespace MsgnR.Server.Domain.Accounts;

public sealed record UserAppInstallation(AppInstallationId Id, AppInstallationClientId ClientId)
    : IEntity<AppInstallationId>;

public sealed class UserAccount : AggregateRoot<UserAccountId>
{
    private UserAccount(UserAccountId id)
        : base(id) { }

    public AccountResourceId ResourceId { get; private init; }
    public ulong AccountNumber { get; private init; }

    public UserProfile? Profile { get; private set; }

    public UserCredentials Credentials { get; private set; } = null!;

    public UserSecurityToken? RefreshToken { get; private set; }

    public AccountPreferences Preferences { get; private set; }

    public UserAppInstallation[] AppInstallations { get; init; } = [];

    public FallbackColor FallbackColor { get; private init; }

    public AddressBookId AddressBookId
    {
        get
        {
            if (field.IsEmpty)
            {
                field = AddressBookId.New();
            }

            return field;
        }
        private init;
    }

    [MemberNotNullWhen(true, nameof(Profile))]
    public bool HasProfile => Profile is not null;

    public static UserAccount Create(
        UserAccountId id,
        AccountResourceId resourceId,
        AddressBookId addressBookId,
        ulong accountNumber,
        UserCredentials credentials,
        FallbackColor fallbackColor,
        UserSecurityToken? refreshToken = null,
        IEnumerable<UserAppInstallation>? installations = null
    ) =>
        new(id)
        {
            ResourceId = resourceId,
            AddressBookId = addressBookId,
            AccountNumber = accountNumber,
            Credentials = credentials,
            RefreshToken = refreshToken,
            AppInstallations = [],
            FallbackColor = fallbackColor,
        };

    public static UserAccount Create(
        UserAccountId id,
        AccountResourceId resourceId,
        AddressBookId addressBookId,
        ulong accountNumber,
        UserCredentials credentials,
        UserProfile userProfile,
        FallbackColor fallbackColor,
        UserSecurityToken? refreshToken = null,
        IEnumerable<UserAppInstallation>? installationIds = null
    ) =>
        new(id)
        {
            ResourceId = resourceId,
            AccountNumber = accountNumber,
            AddressBookId = addressBookId,
            Credentials = credentials,
            Profile = userProfile,
            RefreshToken = refreshToken,
            AppInstallations = [.. installationIds ?? []],
            FallbackColor = fallbackColor,
        };

    public static UserAccount New(Email email, Guid userId) =>
        New(new UserCredentials(UserCredentialsId.Create(userId), [], email));

    public static UserAccount New(UserCredentials credentials) =>
        AccountResourceId
            .New()
            .Let(resourceId =>
                Create(
                    UserAccountId.New(),
                    resourceId,
                    AddressBookId.New(),
                    0,
                    credentials,
                    resourceId.GenerateFallbackColor()
                )
            );

    public static UserAccount New(UserCredentials credentials, UserProfile userProfile) =>
        AccountResourceId
            .New()
            .Let(resourceId =>
                Create(
                    UserAccountId.New(),
                    resourceId,
                    AddressBookId.New(),
                    0,
                    credentials,
                    userProfile,
                    resourceId.GenerateFallbackColor()
                )
            );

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

    public void ValidateAccountData()
    {
        ValidateProfile();

        if (this is not { AddressBookId.IsEmpty: false, ResourceId.IsEmpty: false })
        {
            throw new InvalidOperationException(
                "The account is in and invalid state and cannot be stored."
            );
        }
    }

    private void ValidateProfile()
    {
        if (Profile is null)
        {
            return;
        }

        if (
            Profile
            is not {
                Id.Value.IsEmpty: false,
                Name: { FamilyName: not null, GivenName: not null },
                Email: { Value: not null },
                DisplayName: { Value: not null },
            }
        )
        {
            throw new InvalidOperationException(
                "The client attempted to submit and invalid user profile."
            );
        }
    }

    public void EncodeAndSetPreferences(string data)
    {
        var encodedData = Base64EncodedData.FromData(data);
        SetPreferences(encodedData);
    }

    public void SetPreferences(Base64EncodedData encodedData)
    {
        Preferences = new AccountPreferences(encodedData);
    }

    public string DecodePreferences()
    {
        if (Preferences is not { EncodedData: { IsEmpty: false, Value: not null } encodedData })
        {
            return "{ }";
        }

        return encodedData.Decode();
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
#pragma warning disable CS8509 // The switch expression does not handle all possible values of its input type (it is not exhaustive).
        role switch
        {
            nameof(UserRole.SuperUser) or "superuser" => UserRole.SuperUser,
            nameof(UserRole.Admin) or "admin" => UserRole.Admin,
            nameof(UserRole.Customer) or "customer" => UserRole.Customer,
        };
#pragma warning restore CS8509 // The switch expression does not handle all possible values of its input type (it is not exhaustive).

    public void SetUserProfile(UserProfile profile)
    {
        Profile = profile;
    }

    public void NewProfile(
        AccountUserId userId,
        UserProfileId profileId,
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
            profileId,
            userId,
            email,
            name,
            displayName,
            birthdate,
            phoneNumber
        );

        Credentials = Credentials with { Status = AccountStatus.Active };
    }

    public void UpdateProfile(
        Name? name,
        DisplayName? displayName,
        Birthdate? birthdate,
        PhoneNumber? phoneNumber
    )
    {
        if (!HasProfile)
        {
            throw new InvalidOleVariantTypeException("No profile was found for the given user.");
        }

        Profile = Profile with
        {
            Name = name ?? Profile.Name,
            Birthdate = birthdate ?? Profile.Birthdate,
            PhoneNumber = phoneNumber ?? Profile.PhoneNumber,
        };
    }

    public void SetProfilePhoto(
        FileHandle fileHandle,
        MediaUrl mediaUrl,
        AltText altText,
        DescriptionText description
    )
    {
        if (Profile is null)
            return;

        var avatar = new UserAvatar(UserAvatarId.New(), fileHandle, mediaUrl, altText, description);

        Profile = Profile with { AvatarPhoto = avatar };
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
