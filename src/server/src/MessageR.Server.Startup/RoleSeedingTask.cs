using System.Diagnostics;
using System.Diagnostics.CodeAnalysis;
using MessageR.Server.Core.Accounts;
using Microsoft.AspNetCore.Identity;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Logging;
using Startup;

namespace MessageR.Server.Startup;

/// <summary>
/// A startup task that seeds the default application roles into the identity store if they do not already exist.
/// </summary>
/// <param name="logger">The logger instance.</param>
/// <param name="roleManager">The role manager used to manipulate identity roles.</param>
public sealed class UserRoleSeedingTask(
    ILogger<UserRoleSeedingTask> logger,
    RoleManager<IdentityRole<Guid>> roleManager
) : IWorkerTask
{
    /// <summary>
    /// The name of the activity source used for role seeding telemetry.
    /// </summary>
    public const string ActivitySourceName = "SeedUserRoles";

    [field: AllowNull, MaybeNull]
    private ActivitySource ActivitySource => field ??= new ActivitySource(ActivitySourceName);

    /// <summary>
    /// Ensures all application roles defined in <see cref="UserRole"/> are present in the identity store.
    /// </summary>
    /// <param name="stoppingToken">Cancellation token.</param>
    public async Task ExecuteAsync(CancellationToken stoppingToken)
    {
        using var activity = ActivitySource.CreateActivity(ActivitySourceName, ActivityKind.Client);

        activity?.Start();
        logger.LogInformation(
            "Migration worker starting. ActivitySource={ActivitySource}",
            ActivitySourceName
        );

        var sw = new Stopwatch();
        try
        {
            logger.LogInformation("Trying to seed user roles");
            sw.Start();
            if (await roleManager.Roles.AnyAsync(stoppingToken))
            {
                logger.LogInformation("User roles already exist.");

                return;
            }

            foreach (var roleName in UserRole.AllRoleNames)
            {
                logger.LogInformation("Adding role {role}", roleName);
                var identityRole = new IdentityRole<Guid> { Id = Guid.NewGuid(), Name = roleName };

                await roleManager.CreateAsync(identityRole);
            }

            if (await roleManager.Roles.CountAsync(stoppingToken) != UserRole.AllRoleNames.Length)
            {
                throw new InvalidOperationException("Role seeding failed.");
            }
        }
        catch (OperationCanceledException)
        {
            logger.LogInformation("The operation was canceled before seeding was completed");
            throw;
        }
        catch (Exception e)
        {
            logger.LogError(
                "An error occured while trying to seed " + "user roles.\n{message}\n{trace}",
                e.Message,
                e.StackTrace
            );
            throw;
        }
        finally
        {
            sw.Stop();
            logger.LogInformation(
                "User role seeding task finished in {time}",
                sw.Elapsed.ToString("c")
            );
            activity?.Stop();
        }
    }
}
