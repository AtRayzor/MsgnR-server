using AwesomeAssertions;
using MessageR.Server.Api.Hub;
using MessageR.Server.Api.Models.HubMessages;
using MessageR.Tools.TestUtils;
using Microsoft.AspNetCore.SignalR.Client;
using Microsoft.VisualStudio.Threading;

namespace MessageR.Server.IntegrationTests.Conversations;

public class MessageRHubTwoPartyMessagesTests(AppHostFixture fixture)
    : MessageRHubTestsBase(fixture)
{
    protected override int AuthenticatedUserCount => 2;

    [Fact]
    public async Task Test()
    {
        var hubConnections = CreateHubConnections(2);
        await ConnectUsersToHubAsync(hubConnections);
        var ((conversationId, groupId), message) = await SendDirectMessageAsync(hubConnections);
        await ConnectUsersToGroupAsync(groupId, hubConnections);
        await SendGroupMessageAsync(conversationId, hubConnections);
        await DetachFromGroupAsync(groupId, hubConnections);
        await DisconnectAsync(hubConnections);
    }

    public async Task<(NewConversationNotification, ServerToClientMessage)> SendDirectMessageAsync(
        HubConnection[] hubConnections
    )
    {
        var cts = CreateLinkedCts();
        var ct = cts.Token;
        NewConversationNotification?[] notifications = [null, null];
        ServerToClientMessage?[] messages = [null, null];
        TaskCompletionSource[] notificationsCompletionSources = [new(), new()];
        TaskCompletionSource[] messagesCompletionSources = [new(), new()];
        const string testMessage = "This is a test message";

        for (var i = 0; i < hubConnections.Length; i++)
        {
            var idx = i;
            var connection = hubConnections[idx];
            var notificationTcs = notificationsCompletionSources[idx];
            var messageTcs = messagesCompletionSources[idx];

            connection.On<NewConversationNotification>(
                nameof(IMessageRClient.ReceiveNewConversationNotification),
                n =>
                {
                    notifications[idx] = n;
                    notificationTcs.SetResult();

                    return Task.CompletedTask;
                }
            );

            connection.On<ServerToClientMessage>(
                nameof(IMessageRClient.ReceiveMessageAsync),
                n =>
                {
                    messages[idx] = n;
                    messageTcs.SetResult();

                    return Task.CompletedTask;
                }
            );
        }

        var targetId = AuthenticatedAccounts[1].Base64ResourceId;
        var clientMessage = new ClientToServerMessage(
            null,
            null,
            targetId,
            testMessage,
            DateTimeOffset.UtcNow.ToUnixTimeMilliseconds(),
            null
        );

        var sendTask = hubConnections[0]
            .SendAsync(nameof(MessageRHub.SendMessageAsync), clientMessage, ct);

        cts.CancelAfter(int.MaxValue);
        await Task.WhenAll(
            [
                .. notificationsCompletionSources.Select(tcs => tcs.Task.WithCancellation(ct)),
                .. messagesCompletionSources.Select(tcs => tcs.Task.WithCancellation(ct)),
                sendTask,
            ]
        );

        notifications.Should().AllSatisfy(n => n.Should().BeOfType<NewConversationNotification>());
        messages.Should().AllSatisfy(m => m.Should().BeOfType<ServerToClientMessage>());

        return (notifications[0]!, messages[0]!);
    }
}
