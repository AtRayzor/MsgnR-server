using System.Threading.Channels;
using MessengeR.Server.Services.Account.DTOs;

namespace MessengeR.Server.Services.Account.Messaging;

public interface ISendEmailMessageRequestSource
{
    public IAsyncEnumerable<SendEmailMessageRequestDto> ReadRequests(
        CancellationToken ct = default
    );
}

internal class SendEmailMessageRequestDispatcher: ISendEmailMessageRequestSource
{
    private Channel<SendEmailMessageRequestDto> MessageChannel =>
        field ??= Channel.CreateUnbounded<SendEmailMessageRequestDto>();

    public async Task DispatchAsync(SendEmailMessageRequestDto request)
    {
        await MessageChannel.Writer.WriteAsync(request);
    }

    public IAsyncEnumerable<SendEmailMessageRequestDto> ReadRequests(
        CancellationToken ct = default
    ) => MessageChannel.Reader.ReadAllAsync(ct);
}