using MessageR.Server.Core;
using MessageR.Server.Core.Accounts;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Startup;
using Microsoft.AspNetCore.Identity;
using Startup;

namespace MessageR.Server.Api.Startup.Tasks;

/// <summary>
/// Startup task that creates the configured superuser account (if missing) and assigns the SuperUser role.
/// </summary>
/// <param name="userManager">ASP.NET Core Identity user manager.</param>
/// <param name="superUserOptions">Options containing the super user's credentials.</param>
public class SuperUserSeedingTask(
    UserManager<User> userManager,
    SuperUserOptions superUserOptions,
    IUserAccountRepository repository
) : IWorkerTask
{
    /// <summary>
    /// Executes the seeding of the super user account and role assignment.
    /// </summary>
    /// <param name="stoppingToken">Cancellation token.</param>
    public async Task ExecuteAsync(CancellationToken stoppingToken)
    {
        var email = superUserOptions.Email;
        var password = superUserOptions.Password;

        if (await userManager.FindByEmailAsync(email) is not null)
        {
            return;
        }

        var superuser = new User { UserName = email, Email = email };

        if (await userManager.CreateAsync(superuser, password) is not { Succeeded: true })
        {
            throw new InvalidOperationException("The the super user could not be created.");
        }

        var token = await userManager.GenerateEmailConfirmationTokenAsync(superuser);
        await userManager.ConfirmEmailAsync(superuser, token);

        if (
            await userManager.AddToRoleAsync(superuser, nameof(UserRole.SuperUser))
            is not { Succeeded: true }
        )
        {
            throw new InvalidOperationException(
                "The super user role was not successfully assigned."
            );
        }

        var emailValue = Email.CreateValue(email);
        var superUserAccount = UserAccount.New(
            new UserCredentials(
                UserCredentialsId.Create(superuser.Id),
                [UserRole.SuperUser],
                emailValue,
                AccountStatus.Active,
                EmailStatus.Verified
            ),
            new UserProfile(
                UserProfileId.New(),
                AccountUserId.Create(superuser.Id),
                emailValue,
                new Name(superUserOptions.GivenName, superUserOptions.Birthdate),
                DisplayName.CreateValue(superUserOptions.DisplayName),
                Birthdate.Parse(superUserOptions.Birthdate),
                null
            )
        );
        await repository.StoreAsync(superUserAccount);
    }
}
