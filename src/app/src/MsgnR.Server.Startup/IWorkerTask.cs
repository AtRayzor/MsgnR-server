namespace MsgnR.Server.Startup;

/// <summary>
/// Represents a unit of background work that can be executed by the startup task queue.
/// </summary>
public interface IWorkerTask
{
    /// <summary>
    /// Executes the task logic asynchronously.
    /// </summary>
    /// <param name="stoppingToken">A token that signals when the operation should be canceled.</param>
    /// <returns>A task that completes when the operation has finished.</returns>
    Task ExecuteAsync(CancellationToken stoppingToken);
}
