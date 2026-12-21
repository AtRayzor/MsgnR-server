using Mediator;

namespace MsgnR.Server.Services.Notifications.DTOs;

public readonly record struct SendNotificationDto(DispatchedNotificationRequest NotificationRequest)
    : IRequest;
