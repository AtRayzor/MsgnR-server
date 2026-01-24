using System.Collections.Concurrent;
using System.Diagnostics.CodeAnalysis;
using Microsoft.Extensions.DependencyInjection;

namespace Startup;

/// <summary>
/// A queue that activates and executes registered <see cref="IWorkerTask"/> instances in order.
/// </summary>
/// <param name="scopeFactory">Factory to create service scopes for resolving task instances.</param>
/// <param name="factories">The queue of object factories used to create task instances.</param>
public sealed class TaskQueue(
    IServiceScopeFactory scopeFactory,
    ConcurrentQueue<ObjectFactory> factories
)
{
    [field: AllowNull, MaybeNull]
    private IServiceScope Scope
    {
        get
        {
            if (field is AsyncServiceScope asyncScope)
            {
                asyncScope.DisposeAsync().AsTask().Wait();
            }

            field = scopeFactory.CreateAsyncScope();

            return field;
        }
    }

    /// <summary>
    /// Dequeues and executes the next task in the queue if available.
    /// </summary>
    /// <param name="stoppingToken">Cancellation token to observe.</param>
    /// <returns>True if a task was executed; otherwise false when the queue was empty.</returns>
    public async Task<bool> ExecuteNext(CancellationToken stoppingToken)
    {
        if (!TryActivateNext(out var task))
        {
            return false;
        }

        await task.ExecuteAsync(stoppingToken);

        return true;
    }

    private bool TryActivateNext(
        [MaybeNullWhen(returnValue: false)] out IWorkerTask task
    )
    {
        task = null;

        if (!factories.TryDequeue(out var factory))
        {
            return false;
        }

        task = (IWorkerTask)factory.Invoke(Scope.ServiceProvider, []);

        return true;
    }
}
