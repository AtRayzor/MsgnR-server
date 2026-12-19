using System.Reflection.Metadata;
using Mediator;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Utils;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Notifications;
using MessengeR.Server.Services.Result;
using Microsoft.AspNetCore.Identity;

namespace MessengeR.Server.Services.Account.UseCases;

internal sealed class UpdateEmailVerificationStatusRequestHandler(
    UserManager<User> userManager,
    INotificationDispatcher<DispatchedAccountNotificationRequest> dispatcher
) : IRequestHandler<UpdateEmailVerificationStatusDto, UseCaseResult<Unit>>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        UpdateEmailVerificationStatusDto request,
        CancellationToken cancellationToken
    )
    {
        try
        {
            if (await userManager.FindByEmailAsync(request.Email.Value) is not { } user)
            {
                return UseCaseResult.Failure<Unit>("The requested user was not found");
            }

            var updatedUser = request.EmailStatus switch
            {
                UpdatedEmailStatus.Verified => user.Let(u =>
                {
                    u.EmailConfirmed = true;
                    u.EmailModified = false;
                    return u;
                }),
                UpdatedEmailStatus.Modified => user.Let(u =>
                {
                    u.EmailModified = true;

                    return u;
                }),
                _ => user,
            };

            return await userManager.UpdateAsync(updatedUser) is { Succeeded: true }
                ? await UseCaseResult
                    .Success(Unit.Value)
                    .AlsoAsync(async _ => await DispatchNotifications(request))
                : UseCaseResult.Failure<Unit>(
                    "Failed to update the user's email confirmation status.",
                    statusCode: 500
                );
        }
        catch (Exception exc)
        {
            return exc;
        }
    }

    private async Task DispatchNotifications(UpdateEmailVerificationStatusDto request)
    {
        switch (request.EmailStatus)
        {
            case UpdatedEmailStatus.Verified:
                await dispatcher.DispatchAsync(
                    new DispatchedAccountNotificationRequest(
                        request.ClientId,
                        NotificationAccountStatus.New
                    )
                );
                break;
            case UpdatedEmailStatus.Modified:
                await dispatcher.DispatchAsync(
                    new DispatchedAccountNotificationRequest(
                        request.ClientId,
                        NotificationAccountStatus.Updated
                    )
                );
                break;
        }
    }
}
