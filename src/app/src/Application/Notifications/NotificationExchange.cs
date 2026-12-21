using Microsoft.Extensions.Logging;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Domain;
using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Domain.Conversation.Specs;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Account;
using MsgnR.Server.Services.Conversations;
using MsgnR.Server.Services.Conversations.Messages;

namespace MsgnR.Server.Services.Notifications;

public sealed class NotificationExchange(
    INotificationSource messageNotificationSource,
    INotificationService notificationService,
    IReadRepository<Conversation> readRepository,
    ILogger<NotificationExchange> logger
)
{
    public async Task RunAsync(CancellationToken ct = default)
    {
        try
        {
            await foreach (
                var message in messageNotificationSource
                    .GetNotificationSources()
                    .WithCancellation(ct)
            )
            {
                var notificationId = Guid.CreateVersion7().ToBase64();

                var (notification, clientIds) = message switch
                {
                    DispatchedConversationNotificationRequest dispatchedConversationNotificationRequest =>
                        (
                            BuildConversationRequest(
                                dispatchedConversationNotificationRequest,
                                notificationId
                            ),
                            await GetFIds(dispatchedConversationNotificationRequest.ConversationId)
                        ),
                    DispatchedMessageNotificationRequest dispatchedMessageNotificationRequest => (
                        BuildSingleMessageRequest(
                            dispatchedMessageNotificationRequest,
                            notificationId
                        ),
                        await GetFIds(dispatchedMessageNotificationRequest.ConversationId)
                    ),
                    DispatchedMultipleMessagesNotificationRequest dispatchedMultipleMessagesNotificationRequest =>
                        throw new NotImplementedException(),
                    DispatchedAccountNotificationRequest dispatchedProfileNotificationRequest => (
                        (NotificationBody)
                            new AccountNotificationBody(
                                notificationId,
                                dispatchedProfileNotificationRequest.Status
                            ),
                        (IEnumerable<AppInstallationClientId>)
                            [dispatchedProfileNotificationRequest.ClientId]
                    ),
                    DispatchedTokenVerificationNotificationRequest dispatchedTokenVerificationNotificationRequest =>
                        (
                            new TokenVerificationNotificationBody(
                                notificationId,
                                dispatchedTokenVerificationNotificationRequest.Kind,
                                dispatchedTokenVerificationNotificationRequest.Payload
                            ),
                            [dispatchedTokenVerificationNotificationRequest.ClientId]
                        ),
                };

                await notificationService.SendNotificationAsync(
                    new NotificationRequest([.. clientIds.Select(i => i.Value)], notification),
                    ct
                );
            }
        }
        catch (Exception e)
        {
            logger.LogDebug("{msg}\n{trace}", e.Message, e.StackTrace);
        }
    }

    private SingleItemNotificationBody BuildConversationRequest(
        DispatchedConversationNotificationRequest request,
        string notificationId
    )
    {
        return new SingleItemNotificationBody(
            notificationId,
            nameof(Conversation),
            request.ConversationId.ToBase64()
        );
    }

    private SingleItemNotificationBody BuildSingleMessageRequest(
        DispatchedMessageNotificationRequest request,
        string notificationId
    )
    {
        return new SingleItemNotificationBody(
            notificationId,
            nameof(Message),
            request.MessageId.ToBase64()
        );
    }

    private async ValueTask<IEnumerable<AppInstallationClientId>> GetFIds(
        ConversationId conversationId
    )
    {
        var spec = ConversationInstallationIdsQuerySpec.Create(conversationId);

        if (
            await readRepository.ReadAsync(spec)
            is not { InstallationIds: { Length: > 0 } installationIds }
        )
        {
            return [];
        }

        return installationIds;
    }
}
