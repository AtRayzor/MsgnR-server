using System.Buffers.Text;
using Bogus;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Utils;
using MessageR.Server.Infrastructure.Db;
using MessageR.Tools.TestUtils;
using Microsoft.AspNetCore.Identity;
using Microsoft.EntityFrameworkCore;
using YamlDotNet.Serialization.Converters;

namespace MessageR.Server.IntegrationTests.Utils;

public sealed record TestUser(User User, string Password);

public sealed class AccountSeeder(
    MessageRDbContext dbContext,
    AccountDataContext dataContext
)
    : DbSeeder<AccountDataContext>(dbContext, dataContext)
{
    private const int Seed = 1871;

    public override async ValueTask SeedAsync()
    {
        Randomizer.Seed = new Random(Seed);

        var userFaker = new Faker<TestUser>();
        var accountFaker = new Faker<Account>();

        userFaker.CustomInstantiator(faker =>
            {
                var email = faker.Internet.Email();
                var normalizedEmail = email.ToUpper();
                var password = faker.Internet.Password(20);
                var hasher = new PasswordHasher<User>();

                var user = new User
                {
                    Id = faker.Random.Guid(),
                    Email = email,
                    UserName = email,
                    NormalizedEmail = normalizedEmail,
                    NormalizedUserName = normalizedEmail,
                    SecurityStamp =
                        Base64Encoding.Base64Encode(faker.Random.Guid()),
                    EmailConfirmed = true,
                    TwoFactorEnabled = true,
                };

                user.PasswordHash = hasher.HashPassword(user, password);

                var testUser = new TestUser(user, password);
                DataContext.TestUsers.Add(testUser);

                return testUser;
            }
        );

        var users = userFaker.Generate(20);
        var userIndex = -1;

        accountFaker.CustomInstantiator(faker =>
            {
                var minBd = new DateOnly(1950, 1, 1);
                var maxBd = new DateOnly(2007, 12, 31);
                var name = faker.Name.FirstName();

                var account = new Account
                {
                    Id = faker.Random.Guid(),
                    UserId = users[++userIndex].User.Id,
                    PublicId = faker.Random.Guid(),
                    GivenName = name,
                    FamilyName = faker.Name.LastName(),
                    DisplayName = name,
                    AccountNumber = faker.Random.Long(1_000_000, 9_999_999),
                    Birthdate = faker.Date.BetweenDateOnly(minBd, maxBd),
                    ActivatedAt = faker.Date.RecentOffset().ToUniversalTime(),
                };

                DataContext.Accounts.Add(account);

                return account;
            }
        );
        var accounts = accountFaker.Generate(20);

        var accountIndex = -1;
        var registeredInstallationFaker = new Faker<RegisteredInstallation>();
        registeredInstallationFaker.CustomInstantiator(faker =>
            {
                return new RegisteredInstallation
                {
                    Id = faker.Random.Guid(),
                    InstallationId = faker.Random.Guid().ToBase64(),
                    AccountId = accounts[++accountIndex].Id
                };
            }
        );

        var registerInstallations = registeredInstallationFaker.Generate(20);


        try
        {
            await DbContext.AddRangeAsync(users.Select(tu => tu.User));
            await DbContext.AddRangeAsync(accounts);
            await DbContext.AddRangeAsync(registerInstallations);

            if (await DbContext.SaveChangesAsync() < 1)
            {
                throw new InvalidOperationException(
                    "Account data seeding failed."
                );
            }

            if (
                await DbContext.Users.CountAsync() != 21
                || await DbContext.Accounts.CountAsync() != 20
            )
            {
                throw new InvalidOperationException(
                    "User and/or account tables were not loaded."
                );
            }
        }
        catch (Exception e)
        {
            Console.WriteLine(e);
            throw;
        }
    }
}