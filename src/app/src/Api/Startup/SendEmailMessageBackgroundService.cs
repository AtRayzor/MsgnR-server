using Mediator;
using MsgnR.Server.Services.Account.DTOs;
using MsgnR.Server.Services.Account.Messaging;

namespace MsgnR.Server.Api.Startup;

public class SendEmailMessageBackgroundService(
    ISendEmailMessageRequestSource requestSource,
    IServiceScopeFactory scopeFactory
) : BackgroundService
{
    protected override async Task ExecuteAsync(CancellationToken stoppingToken)
    {
        await foreach (var request in requestSource.ReadRequests(stoppingToken))
        {
            SendMessageWithoutBlocking(request, stoppingToken);
        }
    }

    private void SendMessageWithoutBlocking(
        SendEmailMessageRequestDto request,
        CancellationToken ct
    )
    {
        _ = Task.Run(() => SendMessage(request), ct);
    }

    private async Task SendMessage(SendEmailMessageRequestDto request)
    {
        await using var scope = scopeFactory.CreateAsyncScope();
        var services = scope.ServiceProvider;
        var mediator = services.GetRequiredService<IMediator>();
        await mediator.Send(request);
    }
}
