using Mediator;

namespace MessengeR.Server.Services.Notifications.DTOs;


public readonly record struct SendNotificationDto(DispatchedNotificationRequest NotificationRequest): IRequest;
