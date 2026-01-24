using System.Diagnostics;
using System.Diagnostics.CodeAnalysis;
using MessageR.Server.Infrastructure.Db;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Logging;
using Startup;

namespace MessageR.Server.Startup;

/// <summary>
/// A startup task responsible for applying EF Core database migrations using the configured execution strategy.
/// </summary>
/// <param name="logger">The logger instance.</param>
/// <param name="serviceScopeFactory">Factory to create service scopes for resolving scoped services.</param>
public sealed class MigrationTask(
    ILogger<MigrationTask> logger,
    IServiceScopeFactory serviceScopeFactory
) : IWorkerTask
{
    /// <summary>
    /// The name of the activity source used to trace migration operations.
    /// </summary>
    public const string ActivitySourceName = "Migrations";

    [field: AllowNull, MaybeNull]
    private ActivitySource ActivitySource => field ??= new ActivitySource(ActivitySourceName);

    /// <summary>
    /// Executes the migration process: runs pending EF Core migrations with resiliency and logs timing and errors.
    /// </summary>
    /// <param name="stoppingToken">A cancellation token to stop the operation.</param>
    public async Task ExecuteAsync(CancellationToken stoppingToken)
    {
        using var activity = ActivitySource.CreateActivity("Migration", ActivityKind.Client);

        var sw = Stopwatch.StartNew();
        activity?.Start();
        logger.LogInformation(
            "Migration worker starting. ActivitySource={ActivitySource}",
            ActivitySourceName
        );

        try
        {
            using var scope = serviceScopeFactory.CreateScope();
            var dbContext = scope.ServiceProvider.GetRequiredService<MessageRDbContext>();

            logger.LogInformation("Applying EF Core migrations using execution strategy...");
            await MigrateAsync(dbContext, stoppingToken);

            if (
                await dbContext.Database.GetPendingMigrationsAsync(stoppingToken) is { } pending
                && pending.Any()
            )
            {
                throw new InvalidOperationException("Some migrations may not have been applied.");
            }

            logger.LogInformation("EF Core migrations completed successfully.");
        }
        catch (OperationCanceledException oce) when (stoppingToken.IsCancellationRequested)
        {
            activity?.AddException(oce);
            logger.LogWarning(oce, "Migration worker canceled by request.");
            throw;
        }
        catch (Exception e)
        {
            activity?.AddException(e);
            logger.LogError(e, "Migration worker failed while applying migrations.");
            throw;
        }
        finally
        {
            sw.Stop();
            activity?.Stop();
            logger.LogInformation(
                "Migration worker finished in {ElapsedMs} ms.",
                sw.ElapsedMilliseconds
            );
        }

        logger.LogInformation("Migrations complete. Stopping application.");
    }

    private static async Task MigrateAsync(MessageRDbContext dbContext, CancellationToken token)
    {
        var strategy = dbContext.Database.CreateExecutionStrategy();

        await strategy!.ExecuteAsync(async () =>
        {
            await dbContext.Database.MigrateAsync(token);
        });
    }
}
