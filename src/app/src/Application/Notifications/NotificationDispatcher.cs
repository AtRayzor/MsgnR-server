using System.Threading.Channels;

namespace MessengeR.Server.Services.Notifications;

public interface INotificationSource
{
    public IAsyncEnumerable<DispatchedNotificationRequest> GetNotificationSources();
}

public interface INotificationDispatcher
{
    public ValueTask Dispatch(DispatchedNotificationRequest request);
}

public interface INotificationDispatcher<in TRequest>
    where TRequest : DispatchedNotificationRequest
{
    public ValueTask DispatchAsync(TRequest request);
}

interface INotificationSource<out TRequest>
    where TRequest : DispatchedNotificationRequest
{
    public IAsyncEnumerable<TRequest> GetNotificationSources();
}

public class NotificationDispatcher : INotificationDispatcher, INotificationSource
{
    private Channel<DispatchedNotificationRequest> MessageChannel =>
        field ??= Channel.CreateUnbounded<DispatchedNotificationRequest>();

    public async ValueTask Dispatch(DispatchedNotificationRequest request)
    {
        await MessageChannel.Writer.WriteAsync(request);
    }

    public IAsyncEnumerable<DispatchedNotificationRequest> GetNotificationSources() =>
        MessageChannel.Reader.ReadAllAsync();
}

public sealed class NotificationDispatcher<TRequest>(NotificationDispatcher dispatcher)
    : INotificationSource<TRequest>,
        INotificationDispatcher<TRequest>
    where TRequest : DispatchedNotificationRequest
{
    public async ValueTask DispatchAsync(TRequest request) => await dispatcher.Dispatch(request);

    public IAsyncEnumerable<TRequest> GetNotificationSources() =>
        dispatcher.GetNotificationSources().OfType<TRequest>();
}
