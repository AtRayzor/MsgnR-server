using Mediator;
using MsgnR.Server.Services.Notifications.DTOs;

namespace MsgnR.Server.Services.Notifications.UseCases;

public class SendNotificationHandler(INotificationDispatcher dispatcher)
    : IRequestHandler<SendNotificationDto>
{
    public async ValueTask<Unit> Handle(
        SendNotificationDto request,
        CancellationToken cancellationToken
    )
    {
        await dispatcher.Dispatch(request.NotificationRequest);

        return Unit.Value;
    }
}
