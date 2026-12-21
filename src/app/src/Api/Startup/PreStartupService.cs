using MsgnR.Server.Startup;

namespace MsgnR.Server.Api.Startup;

public class PreStartupService(TaskQueue taskQueue, ILogger<PreStartupService> logger)
    : IHostedService,
        IDisposable
{
    public async Task StartAsync(CancellationToken cancellationToken)
    {
        logger.LogInformation("Running pre-startup tasks");

        try
        {
            while (
                !cancellationToken.IsCancellationRequested
                && await taskQueue.ExecuteNext(cancellationToken)
            ) { }
        }
        catch (Exception e)
        {
            logger.LogError(e, "An error occurred while running pre-startup tasks");
            throw;
        }

        logger.LogInformation("All pre-startup tasks were completed successfully");
    }

    public Task StopAsync(CancellationToken cancellationToken)
    {
        return Task.CompletedTask;
    }

    public void Dispose()
    {
        // TODO release managed resources here
    }
}
