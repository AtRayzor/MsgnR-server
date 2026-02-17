using System;
using AwesomeAssertions;
using MessageR.Server.Core;
using MessageR.Server.Core.Accounts;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using Xunit;

namespace MessageR.Server.Domain.Tests.accounts;

public class UseAccountTests
{
    [Fact]
    public void Create_CorrectlyConstructsAccountEntity()
    {
        var credentials = new UserCredentials(
            UserCredentialsId.Create(Guid.CreateVersion7()),
            [UserRole.Customer],
            Email.CreateValue("jack.black@example.com"),
            AccountStatus.Active,
            EmailStatus.Verified
        );

        const ulong accountNumber = 000000000012;
        var userAccountId = UserAccountId.New();
        var resourceId = AccountResourceId.New();
        var userAccount = UserAccount.Create(userAccountId, resourceId, accountNumber, credentials);

        userAccount.Id.Should().Be(userAccountId);
        userAccount.ResourceId.Should().Be(resourceId);
        userAccount.AccountNumber.Should().Be(accountNumber);
        userAccount.Credentials.Should().BeEquivalentTo(credentials);
        userAccount.Profile.Should().BeNull();
    }

    [Fact]
    public void Create_CorrectlyConstructsAccountEntityWithProfile()
    {
        var email = Email.CreateValue("jack.black@example.com");
        var credentials = new UserCredentials(
            UserCredentialsId.Create(Guid.CreateVersion7()),
            [UserRole.Customer],
            email,
            AccountStatus.Active,
            EmailStatus.Verified
        );
        var profile = new UserProfile(
            UserProfileId.New(),
            AccountUserId.New(),
            email,
            new Name("Jack", "Black"),
            DisplayName.CreateValue("Jack Black"),
            new Birthdate(new DateOnly(1981, 1, 3)),
            new PhoneNumber("1", "215", "319-3412")
        );

        const ulong accountNumber = 000000000012;
        var userAccountId = UserAccountId.New();
        var accountResourceId = AccountResourceId.New();
        var userAccount = UserAccount.Create(
            userAccountId,
            accountResourceId,
            accountNumber,
            credentials,
            profile
        );

        userAccount.Id.Should().Be(userAccountId);
        userAccount.AccountNumber.Should().Be(accountNumber);
        userAccount.Credentials.Should().BeEquivalentTo(credentials);
        userAccount.Profile.Should().BeEquivalentTo(profile);
    }

    [Fact]
    public void New_CorrectlyConstructsAccountEntity()
    {
        var credentials = new UserCredentials(
            UserCredentialsId.Create(Guid.CreateVersion7()),
            [UserRole.Customer],
            Email.CreateValue("jack.black@example.com"),
            AccountStatus.Active,
            EmailStatus.Verified
        );

        var userAccount = UserAccount.New(credentials);

        userAccount.Id.Value.Should().NotBe(Guid.Empty);
        userAccount.AccountNumber.Should().Be(0);
        userAccount.Credentials.Should().BeEquivalentTo(credentials);
        userAccount.Profile.Should().BeNull();
    }

    [Fact]
    public void New_CorrectlyConstructsAccountEntityWithProfile()
    {
        var email = Email.CreateValue("jack.black@example.com");
        var credentials = new UserCredentials(
            UserCredentialsId.Create(Guid.CreateVersion7()),
            [UserRole.Customer],
            email,
            AccountStatus.Active,
            EmailStatus.Verified
        );
        var profile = new UserProfile(
            UserProfileId.New(),
            AccountUserId.New(),
            email,
            new Name("Jack", "Black"),
            DisplayName.CreateValue("Jack Black"),
            new Birthdate(new DateOnly(1981, 1, 3)),
            new PhoneNumber("1", "215", "319-3412")
        );

        var userAccount = UserAccount.New(credentials, profile);

        userAccount.Id.Value.Should().NotBe(Guid.Empty);
        userAccount.AccountNumber.Should().Be(0);
        userAccount.Credentials.Should().BeEquivalentTo(credentials);
        userAccount.Profile.Should().BeEquivalentTo(profile);
    }

    [Theory]
    [InlineData(AccountStatus.Created, EmailStatus.Modified)]
    [InlineData(AccountStatus.Active, EmailStatus.Unverified)]
    [InlineData(AccountStatus.Suspended, EmailStatus.Unverified)]
    public void UpdateAccountStatuses_InvalidStates(
        AccountStatus accountStatus,
        EmailStatus emailStatus
    )
    {
        var account = UserAccountFactory.Create();

        var action = () =>
        {
            account.UpdateStatuses(accountStatus, emailStatus);
        };

        action.Should().Throw<ArgumentOutOfRangeException>();
    }

    [Theory]
    [InlineData(
        AccountStatus.Created,
        EmailStatus.Modified,
        AccountStatus.Created,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Active,
        EmailStatus.Unverified,
        AccountStatus.Created,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Active,
        EmailStatus.Verified,
        AccountStatus.Created,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Active,
        EmailStatus.Modified,
        AccountStatus.Created,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Suspended,
        EmailStatus.Unverified,
        AccountStatus.Created,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Suspended,
        EmailStatus.Verified,
        AccountStatus.Created,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Suspended,
        EmailStatus.Modified,
        AccountStatus.Created,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Created,
        EmailStatus.Unverified,
        AccountStatus.Active,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Active,
        EmailStatus.Unverified,
        AccountStatus.Active,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Suspended,
        EmailStatus.Unverified,
        AccountStatus.Active,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Suspended,
        EmailStatus.Modified,
        AccountStatus.Active,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Created,
        EmailStatus.Unverified,
        AccountStatus.Active,
        EmailStatus.Modified
    )]
    [InlineData(
        AccountStatus.Created,
        EmailStatus.Verified,
        AccountStatus.Active,
        EmailStatus.Modified
    )]
    [InlineData(
        AccountStatus.Created,
        EmailStatus.Modified,
        AccountStatus.Active,
        EmailStatus.Modified
    )]
    [InlineData(
        AccountStatus.Active,
        EmailStatus.Unverified,
        AccountStatus.Active,
        EmailStatus.Modified
    )]
    [InlineData(
        AccountStatus.Suspended,
        EmailStatus.Unverified,
        AccountStatus.Active,
        EmailStatus.Modified
    )]
    [InlineData(
        AccountStatus.Suspended,
        EmailStatus.Modified,
        AccountStatus.Active,
        EmailStatus.Modified
    )]
    [InlineData(
        AccountStatus.Created,
        EmailStatus.Unverified,
        AccountStatus.Suspended,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Created,
        EmailStatus.Verified,
        AccountStatus.Suspended,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Created,
        EmailStatus.Modified,
        AccountStatus.Suspended,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Active,
        EmailStatus.Unverified,
        AccountStatus.Suspended,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Active,
        EmailStatus.Modified,
        AccountStatus.Suspended,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Suspended,
        EmailStatus.Unverified,
        AccountStatus.Suspended,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Suspended,
        EmailStatus.Modified,
        AccountStatus.Suspended,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Created,
        EmailStatus.Unverified,
        AccountStatus.Suspended,
        EmailStatus.Modified
    )]
    [InlineData(
        AccountStatus.Created,
        EmailStatus.Verified,
        AccountStatus.Suspended,
        EmailStatus.Modified
    )]
    [InlineData(
        AccountStatus.Created,
        EmailStatus.Modified,
        AccountStatus.Suspended,
        EmailStatus.Modified
    )]
    [InlineData(
        AccountStatus.Active,
        EmailStatus.Unverified,
        AccountStatus.Suspended,
        EmailStatus.Modified
    )]
    [InlineData(
        AccountStatus.Active,
        EmailStatus.Verified,
        AccountStatus.Suspended,
        EmailStatus.Modified
    )]
    [InlineData(
        AccountStatus.Suspended,
        EmailStatus.Unverified,
        AccountStatus.Suspended,
        EmailStatus.Modified
    )]
    [InlineData(
        AccountStatus.Suspended,
        EmailStatus.Verified,
        AccountStatus.Suspended,
        EmailStatus.Modified
    )]
    public void UpdateAccountStatuses_InvalidTransitions(
        AccountStatus initialStatus,
        EmailStatus initialEmailStatus,
        AccountStatus accountStatus,
        EmailStatus emailStatus
    )
    {
        var account = UserAccount.Create(
            UserAccountId.New(),
            AccountResourceId.New(),
            1032,
            UserAccountFactory.CreateCredentials() with
            {
                Status = initialStatus,
                EmailStatus = initialEmailStatus,
            },
            UserAccountFactory.CreateProfile()
        );

        var action = () =>
        {
            account.UpdateStatuses(accountStatus, emailStatus);
        };

        action.Should().Throw<ArgumentException>();
    }

    [Theory]
    [InlineData(
        AccountStatus.Created,
        EmailStatus.Unverified,
        AccountStatus.Created,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Created,
        EmailStatus.Verified,
        AccountStatus.Created,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Created,
        EmailStatus.Verified,
        AccountStatus.Active,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Active,
        EmailStatus.Verified,
        AccountStatus.Active,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Suspended,
        EmailStatus.Verified,
        AccountStatus.Active,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Suspended,
        EmailStatus.Verified,
        AccountStatus.Suspended,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Active,
        EmailStatus.Verified,
        AccountStatus.Suspended,
        EmailStatus.Verified
    )]
    [InlineData(
        AccountStatus.Suspended,
        EmailStatus.Modified,
        AccountStatus.Suspended,
        EmailStatus.Modified
    )]
    [InlineData(
        AccountStatus.Active,
        EmailStatus.Modified,
        AccountStatus.Suspended,
        EmailStatus.Modified
    )]
    public void UpdateAccountStatuses_ValidTransitions(
        AccountStatus initialStatus,
        EmailStatus initialEmailStatus,
        AccountStatus accountStatus,
        EmailStatus emailStatus
    )
    {
        var account = UserAccount.Create(
            UserAccountId.New(),
            AccountResourceId.New(),
            1032,
            UserAccountFactory.CreateCredentials() with
            {
                Status = initialStatus,
                EmailStatus = initialEmailStatus,
            },
            UserAccountFactory.CreateProfile()
        );

        var action = () =>
        {
            account.UpdateStatuses(accountStatus, emailStatus);
        };

        action.Should().NotThrow();
    }
}

file static class UserAccountFactory
{
    public static UserAccount Create()
    {
        return UserAccount.New(CreateCredentials(), CreateProfile());
    }

    public static UserProfile CreateProfile()
    {
        var email = Email.CreateValue("jack.black@example.com");

        return new UserProfile(
            UserProfileId.New(),
            AccountUserId.New(),
            email,
            new Name("Jack", "Black"),
            DisplayName.CreateValue("Jack Black"),
            new Birthdate(new DateOnly(1981, 1, 3)),
            new PhoneNumber("1", "215", "319-3412")
        );
    }

    public static UserCredentials CreateCredentials()
    {
        var email = Email.CreateValue("jack.black@example.com");

        return new UserCredentials(
            UserCredentialsId.Create(Guid.CreateVersion7()),
            [UserRole.Customer],
            email,
            AccountStatus.Active,
            EmailStatus.Verified
        );
    }
}
