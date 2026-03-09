using Mediator;
using MessageR.Server.Api.Auth;
using MessageR.Server.Api.Models.HubMessages;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Accounts.Specs;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.UserConversations;
using MessengeR.Server.Services.Conversations.DTOs;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.SignalR;

namespace MessageR.Server.Api.Hub;

[Authorize]
public partial class MessageRHub(
    IMediator mediator,
    IConnectionTracker connectionTracker,
    IGroupTracker groupTracker,
    IReadRepository<Account> readRepository,
    ILogger<MessageRHub> logger
) : Hub<IMessageRClient>
{
    public override async Task OnConnectedAsync()
    {
        if (Context.User is not { AccountId: { } accountId })
        {
            throw new BadHttpRequestException("The current user is not authorized.", 401);
        }

        if (
            await readRepository.ReadAsync(UserResourceIdQuerySpec.Create(accountId))
            is not { ResourceId: var resourceId }
        )
        {
            throw new BadHttpRequestException("The requested user was not found.", 400);
        }

        connectionTracker.AddConnection(resourceId.ToBase64(), Context.ConnectionId);

        var result = await mediator.Send(
            new UserConversationsQueryDto(UserConversationAccountId.Create(resourceId.Value))
        );

        var base64UserResourceId = resourceId.ToBase64();

        if (result.Success)
        {
            foreach (var groupId in result.Dto.Select(dto => dto.GroupId))
            {
                var base64GroupId = groupId.ToBase64();
                groupTracker.AddUserToGroup(base64UserResourceId, base64GroupId);
            }
        }
    }

    public async Task SendMessageAsync(ClientToServerMessage messageModel)
    {
        LoggerMethods.MessageReceived(logger);

        try
        {
            if (Context.User is not { AccountId: { } accountId })
            {
                throw new BadHttpRequestException("Unauthorized.", statusCode: 401);
            }

            if (
                await readRepository.ReadAsync(UserResourceIdQuerySpec.Create(accountId))
                is not { ResourceId.Value: var resourceId }
            )
            {
                throw new BadHttpRequestException("The requested user was not found.", 400);
            }

            var (conversationId, text) = await GetConversationInfo(accountId, resourceId);

            ReceivedMessageDto? dto = messageModel switch
            {
                { Id: null, SentAt: { } sentAt, EditedAt: null } => new ReceivedNewMessageDto(
                    ConversationId.FromBase64(conversationId),
                    MessageSenderId.FromBase64(accountId),
                    MessageText.CreateValue(text),
                    DateTimeOffset.FromUnixTimeMilliseconds(sentAt)
                ),
                { Id: { } id, SentAt: { } sentAt, EditedAt: { } editedAt } =>
                    new ReceivedUpdatedMessageDto(
                        ConversationMessageId.FromBase64(id),
                        ConversationId.FromBase64(conversationId),
                        MessageSenderId.FromBase64(accountId),
                        MessageText.CreateValue(text),
                        DateTimeOffset.FromUnixTimeMilliseconds(sentAt),
                        DateTimeOffset.FromUnixTimeMilliseconds(editedAt)
                    ),
                _ => null,
            };

            if (dto is null)
            {
                throw new BadHttpRequestException("Invalid request body", 400);
            }

            var response = await mediator.Send(dto);

            if (!response.Success)
            {
                return;
            }

            var groupId = response.Dto.GroupId.ToBase64();

            var serverToClientMessage = new ServerToClientMessage(
                response.Dto.ConversationId.ToBase64(),
                response.Dto.MessageId.ToBase64(),
                response.Dto.UserDisplayName.Value,
                response.Dto.MessageId.ToBase64(),
                response.Dto.Text.Value,
                response.Dto.SentAt.ToUnixTimeMilliseconds(),
                response.Dto.EditedAt?.ToUnixTimeMilliseconds()
            );

            if (messageModel.TargetUserId is { } targetId)
            {
                await SendNotificationsAsync(
                    conversationId,
                    groupId,
                    [resourceId.ToBase64(), targetId],
                    serverToClientMessage
                );

                return;
            }

            LoggerMethods.MessageSent(logger, serverToClientMessage.MessageId, groupId);
            var group = Clients.Group(groupId);
            await group.ReceiveMessageAsync(serverToClientMessage);
        }
        catch (Exception e)
        {
            throw;
        }

        return;

        async ValueTask<(string conversationId, string text)> GetConversationInfo(
            string accountId,
            Guid resourceId
        )
        {
            switch (messageModel)
            {
                case { ConversationId: { } conversationId, Text: { } text }:
                {
                    return (conversationId, text);
                }
                case { TargetUserId: { } targetUserId, Text: { } text }:
                {
                    var res = await mediator.Send(
                        new CreateConversationCommandDto(
                            UserAccountId.FromBase64(accountId),
                            ConversationOwnerId.Create(resourceId),
                            null,
                            [
                                GroupMemberId.Create(resourceId),
                                GroupMemberId.FromBase64(targetUserId),
                            ]
                        )
                    );

                    return res.Success
                        ? (res.Dto.Id.ToBase64(), text)
                        : throw new BadHttpRequestException(
                            res.Error.Message,
                            res.Error.StatusCode
                        );
                }
                default:
                    throw new BadHttpRequestException("Bad request", statusCode: 400);
            }
        }
    }

    public async Task AddNewConversationAsync(CreateConversationCommandMessage command)
    {
        var userAccountId = GetAccountId();
        var commandDto = new CreateConversationCommandDto(
            userAccountId,
            ConversationOwnerId.FromBase64(command.OwnerId),
            GroupName.CreateValue(command.GroupName),
            command.MemberIds.Select(mId => GroupMemberId.FromBase64(mId))
        );
        var response = await mediator.Send(commandDto);

        if (!response.Success)
        {
            return;
        }

        var groupId = response.Dto.GroupId.ToBase64();

        foreach (var memberId in command.MemberIds)
        {
            groupTracker.AddUserToGroup(memberId, groupId);
        }

        await SendNotificationsAsync(response.Dto.Id.ToBase64(), groupId, command.MemberIds);
    }

    public async Task AttachAsync(string groupId)
    {
        LoggerMethods.AttachToGroupRequested(logger, groupId);
        await Groups.AddToGroupAsync(Context.ConnectionId, groupId);
        await Clients.Caller.ConfirmAttachedToGroup(groupId);
    }

    public Task DetachAsync(string groupId)
    {
        return Groups.RemoveFromGroupAsync(Context.ConnectionId, groupId);
    }

    public override async Task OnDisconnectedAsync(Exception? exception)
    {
        if (Context.User is not { AccountId: { } accountId })
        {
            throw new BadHttpRequestException("The current user is not authorized.", 401);
        }

        if (
            await readRepository.ReadAsync(UserResourceIdQuerySpec.Create(accountId))
            is not { ResourceId: var resourceId }
        )
        {
            throw new BadHttpRequestException("The requested user was not found.", 400);
        }

        var result = await mediator.Send(
            new UserConversationsQueryDto(UserConversationAccountId.Create(resourceId.Value))
        );

        var base64UserResourceId = resourceId.ToBase64();

        if (result.Success)
        {
            foreach (var groupId in result.Dto.Select(dto => dto.GroupId))
            {
                var base64GroupId = groupId.ToBase64();
                groupTracker.RemoveUserFromGroup(base64UserResourceId, base64GroupId);
            }
        }

        connectionTracker.RemoveConnection(resourceId.ToBase64(), Context.ConnectionId);
    }

    private async ValueTask SendNotificationsAsync(
        string id,
        string groupId,
        IEnumerable<string> memberIds,
        ServerToClientMessage? serverToClientMessage = null
    )
    {
        var tempGroupId = Guid.CreateVersion7().ToBase64();

        foreach (var memberId in memberIds)
        {
            groupTracker.AddUserToGroup(memberId, groupId);
        }

        foreach (var connectionId in groupTracker.GetActiveGroupConnections(groupId))
        {
            await Groups.AddToGroupAsync(connectionId, tempGroupId);
        }

        var tempGroup = Clients.Group(tempGroupId);

        await tempGroup.ReceiveNewConversationNotification(
            new NewConversationNotification(id, groupId)
        );

        if (serverToClientMessage is not null)
        {
            await tempGroup.ReceiveMessageAsync(serverToClientMessage);
        }

        foreach (var connectionId in groupTracker.GetActiveGroupConnections(groupId))
        {
            await Groups.RemoveFromGroupAsync(connectionId, tempGroupId);
        }
    }

    private UserAccountId GetAccountId()
    {
        return Context.User?.AccountId is { } accountId
            ? UserAccountId.FromBase64(accountId)
            : throw new BadHttpRequestException("The current user is not authorized.", 401);
    }

    private static partial class LoggerMethods
    {
        [LoggerMessage(LogLevel.Debug, "A user has requested to join the group with id {groupId}")]
        public static partial void AttachToGroupRequested(ILogger logger, string groupId);

        [LoggerMessage(
            LogLevel.Information,
            "A message was received from the client with sender Id "
        )]
        public static partial void MessageReceived(ILogger logger);

        [LoggerMessage(
            LogLevel.Information,
            "A message with id {messageId} has been sent to all "
                + "clients in the group with id {groupId} "
        )]
        public static partial void MessageSent(ILogger logger, string messageId, string groupId);
    }
}
