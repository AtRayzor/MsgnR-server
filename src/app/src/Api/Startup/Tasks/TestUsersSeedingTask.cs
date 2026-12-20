using MessageR.Server.Core;
using MessageR.Server.Core.Accounts;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using Microsoft.AspNetCore.Identity;
using Startup;

namespace MessageR.Server.Api.Startup.Tasks;

public class TestUsersSeedingTask(
    IHostEnvironment hostEnvironment,
    UserManager<User> userManager,
    IUserAccountRepository repository,
    TestUserOptions options,
    ILogger<TestUsersSeedingTask> logger
) : IWorkerTask
{
    public async Task ExecuteAsync(CancellationToken stoppingToken)
    {
        if (!hostEnvironment.IsDevelopment() && !hostEnvironment.IsStaging())
        {
            return;
        }

        await SeedUsers();
    }

    private async ValueTask SeedUsers()
    {
        foreach (var option in options.Items)
        {
            try
            {
                await SeedUser(option);
            }
            catch (Exception e)
            {
                logger.LogError(
                    e,
                    "Seeding failed for the user with display name {0}.",
                    option.DisplayName
                );
            }
        }
    }

    private async ValueTask SeedUser(TestUserOptionsItem itemOptions)
    {
        var email = itemOptions.Email;
        var password = itemOptions.Password;

        if (await userManager.FindByEmailAsync(email) is not null)
        {
            return;
        }

        var testUser = new User { UserName = email, Email = email };

        if (await userManager.CreateAsync(testUser, password) is not { Succeeded: true })
        {
            throw new InvalidOperationException(
                $"The test user with display name {itemOptions.DisplayName}."
            );
        }

        var token = await userManager.GenerateEmailConfirmationTokenAsync(testUser);
        await userManager.ConfirmEmailAsync(testUser, token);

        if (
            await userManager.AddToRoleAsync(testUser, nameof(UserRole.Customer))
            is not { Succeeded: true }
        )
        {
            throw new InvalidOperationException(
                "The super user role was not successfully assigned."
            );
        }

        var emailValue = Email.CreateValue(email);
        var testUserAccount = UserAccount.New(
            new UserCredentials(
                UserCredentialsId.Create(testUser.Id),
                [UserRole.Customer],
                emailValue,
                AccountStatus.Active,
                EmailStatus.Verified
            ),
            new UserProfile(
                UserProfileId.New(),
                AccountUserId.Create(testUser.Id),
                emailValue,
                new Name(itemOptions.GivenName, itemOptions.Birthdate),
                DisplayName.CreateValue(itemOptions.DisplayName),
                Birthdate.Parse(itemOptions.Birthdate),
                PhoneNumber.CreateOrNull(itemOptions.PhoneNumber)
            )
        );

        try
        {
            await repository.StoreAsync(testUserAccount);
        }
        catch (Exception e)
        {
            Console.WriteLine(e);
        }
    }
}
