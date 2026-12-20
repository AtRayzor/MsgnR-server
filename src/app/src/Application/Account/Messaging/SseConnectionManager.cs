using System.Collections.Concurrent;
using System.Threading.Channels;

namespace MessengeR.Server.Services.Account.Messaging;

public class SseConnectionManager
{
    private ConcurrentDictionary<string, Channel<MessageEvent?>> Channels => field ??= [];

    public Channel<MessageEvent?> GetOrCreateChannel(string clientId)
    {
        Channels.TryAdd(clientId, Channel.CreateUnbounded<MessageEvent?>());

        return Channels[clientId];
    }

    public void CloseChannel(string clientId) => Channels.TryRemove(clientId, out _);
}
