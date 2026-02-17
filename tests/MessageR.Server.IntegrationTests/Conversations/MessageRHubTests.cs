using System.Net;
using System.Net.Http.Json;
using AwesomeAssertions;
using MessageR.Server.Api.Hub;
using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Api.Models.AddressBook;
using MessageR.Server.Api.Models.Conversations;
using MessageR.Server.Api.Models.HubMessages;
using MessageR.Server.Core.Utils;
using MessageR.Server.IntegrationTests.Utils;
using MessageR.Tools.TestUtils;
using Microsoft.AspNetCore.SignalR.Client;
using Microsoft.Testing.Platform.Services;
using Microsoft.VisualStudio.Threading;
using Xunit.Sdk;

namespace MessageR.Server.IntegrationTests.Conversations;

public class MessageRHubTests(AppHostFixture fixture) : MessageRHubTestsBase(fixture)
{
    protected override int AuthenticatedUserCount => 3;

    [Fact]
    public async Task Test()
    {
        var hubConnections = CreateHubConnections(3);
        await ConnectUsersToHubAsync(hubConnections);
        var (id, groupId) = await CreateConversationAsync(hubConnections);
        await ConnectUsersToGroupAsync(groupId, hubConnections);
        var message = await SendGroupMessageAsync(id, hubConnections);
        await UpdateMessageAsync(message, hubConnections);
        await DetachFromGroupAsync(groupId, hubConnections);
        await DisconnectAsync(hubConnections);
    }

    private async Task<ContactsQueryEndpointResponseModel[]> AccessAddressBookContacts()
    {
        var authenticatedOwner = AuthenticatedAccounts[0];
        var requestMessage = new HttpRequestMessage(HttpMethod.Get, "/api/v1/address-book/contacts")
        {
            Headers =
            {
                {
                    nameof(HttpRequestHeader.Authorization),
                    $"Bearer {authenticatedOwner.AccessToken}"
                },
            },
        };
        var response = await Client.SendAsync(requestMessage);

        response.StatusCode.Should().Be(HttpStatusCode.OK);

        var body = await response.Content.ReadFromJsonAsync<ContactsQueryEndpointResponseModel[]>();

        body.Should().NotBeNull();

        return body;
    }

    private async Task<NewConversationNotification> CreateConversationAsync(
        HubConnection[] hubConnections
    )
    {
        var cts = CancellationTokenSource.CreateLinkedTokenSource(
            TestContext.Current.CancellationToken
        );
        var ct = cts.Token;
        TaskCompletionSource[] completionSources = [new(), new(), new()];
        NewConversationNotification?[] notifications = [null, null, null];
        const string groupName = "Group0";

        for (var i = 0; i < hubConnections.Length; i++)
        {
            var idx = i;
            var connection = hubConnections[idx];
            var tcs = completionSources[idx];

            connection.On<NewConversationNotification>(
                nameof(IMessageRClient.ReceiveNewConversationNotification),
                notification =>
                {
                    notifications[idx] = notification;
                    tcs.SetResult();

                    return Task.CompletedTask;
                }
            );
        }

        var command = new CreateConversationCommandMessage(
            AuthenticatedAccounts[0].Base64ResourceId,
            [.. AuthenticatedAccounts.Select(aa => aa.Base64ResourceId)],
            groupName
        );
        var sendTask = hubConnections[0]
            .SendAsync(nameof(MessageRHub.AddNewConversationAsync), command, ct);

        cts.CancelAfter(int.MaxValue);
        await Task.WhenAll(
            [.. completionSources.Select(tcs => tcs.Task.WithCancellation(ct)), sendTask]
        );

        notifications.Should().AllSatisfy(n => n.Should().BeOfType<NewConversationNotification>());

        return notifications[0]!;
    }

    private async Task UpdateMessageAsync(
        ServerToClientMessage currentMessage,
        HubConnection[] hubConnections
    )
    {
        var cts = CreateLinkedCts();
        var ct = cts.Token;
        ServerToClientMessage?[] userMessages = [null, null, null];
        TaskCompletionSource[] completionSources = [new(), new(), new()];

        const string updatedMessageText = "This is an updated test message.";

        for (var i = 0; i < hubConnections.Length; i++)
        {
            var idx = i;
            var connection = hubConnections[idx];
            var tcs = completionSources[idx];

            connection.On(
                nameof(IMessageRClient.ReceiveMessageAsync),
                (ServerToClientMessage message) =>
                {
                    userMessages[idx] = message;
                    tcs.SetResult();

                    return Task.CompletedTask;
                }
            );
        }

        var clientMessage = new ClientToServerMessage(
            currentMessage.MessageId,
            currentMessage.ConversationId,
            null,
            updatedMessageText,
            currentMessage.SentAt,
            DateTimeOffset.UtcNow.ToUnixTimeMilliseconds()
        );

        var sendTask = hubConnections[0]
            .SendAsync(nameof(MessageRHub.SendMessageAsync), clientMessage, cancellationToken: ct);

        await Task.WhenAll(
            [.. completionSources.Select(tcs => tcs.Task.WithCancellation(ct)), sendTask]
        );

        userMessages.Should().AllSatisfy(message => message.Should().NotBeNull());
    }
}
