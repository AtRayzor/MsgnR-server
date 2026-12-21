using System.Collections.Concurrent;
using System.Diagnostics.CodeAnalysis;
using Microsoft.Extensions.DependencyInjection;

namespace MsgnR.Server.Startup;

/// <summary>
/// Builder for registering startup worker tasks and constructing a <see cref="TaskQueue"/>.
/// </summary>
/// <param name="serviceProvider">The application service provider used to resolve dependencies.</param>
public sealed class TaskQueueBuilder(IServiceProvider serviceProvider)
{
    /// <summary>
    /// The queue of factories that will be used to create <see cref="IWorkerTask"/> instances in order.
    /// </summary>
    [field: AllowNull, MaybeNull]
    public ConcurrentQueue<ObjectFactory> Factories => field ??= [];

    /// <summary>
    /// Registers a task type to be executed by the task queue.
    /// </summary>
    /// <typeparam name="TTask">The concrete type of the task to register.</typeparam>
    /// <returns>The builder instance for chaining.</returns>
    public TaskQueueBuilder RegisterTask<TTask>()
        where TTask : IWorkerTask
    {
        var taskFactory = ActivatorUtilities.CreateFactory(typeof(TTask), []);
        Factories.Enqueue(taskFactory);

        return this;
    }

    /// <summary>
    /// Builds the <see cref="TaskQueue"/> using the registered task factories.
    /// </summary>
    /// <returns>A configured <see cref="TaskQueue"/> instance.</returns>
    public TaskQueue BuildQueue()
    {
        var scopeFactory = serviceProvider.GetRequiredService<IServiceScopeFactory>();

        return new TaskQueue(scopeFactory, Factories);
    }
}
