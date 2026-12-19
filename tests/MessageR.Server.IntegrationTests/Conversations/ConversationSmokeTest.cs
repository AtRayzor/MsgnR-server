using System.Net.Http.Headers;
using AppHost;
using AwesomeAssertions;
using Bogus;
using MessageR.Server.Api.Hub;
using MessageR.Server.Api.Models.Conversations;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Utils;
using MessageR.Server.IntegrationTests.Utils;
using MessageR.Tools.TestUtils;
using MessengeR.Server.Services.Notifications;
using Microsoft.AspNetCore.SignalR.Client;

namespace MessageR.Server.IntegrationTests.Conversations;

public class ConversationSmokeTest(AppHostFixture fixture)
    : IClassFixture<AppHostFixture>,
        IAsyncLifetime
{
    private const string CreateConversationPath = "/api/v1/conversation:create";
    private const string SendMessagePath = "/api/v1/conversations/message:send";

    private HttpClient Client => field ??= fixture.CreateClient();

    private AccountDataContext AccountData =>
        field ??= fixture.GetDataContext<AccountDataContext>();

    private Account[] TestAccounts => field ??= [.. AccountData.Accounts[..4]];

    private TestUser[] TestUsers => field ??= [.. AccountData.TestUsers[..4]];

    private List<string> AccessTokens => field ??= [];

    private string[] TestUserResourceIds =>
        field ??= [.. TestAccounts.Select(ta => ta.PublicId.ToBase64())];

    private Faker Faker => field ??= new() { Random = new Randomizer(8321) };

    private string AccessToken => AccessTokens[0];

    [Fact]
    public async Task RunTest()
    {
        var conversationId = await CreateConversation();
        await SendMessageAsync(conversationId);
    }

    public async ValueTask InitializeAsync()
    {
        for (var i = 0; i < 4; i++)
        {
            var testUser = TestUsers[i];
            var testAccount = TestAccounts[i];
            var accessToken = await SignInUtils.SignInAccountAsync(
                testUser,
                testAccount.RegisteredInstallations.First().InstallationId,
                Client
            );

            AccessTokens.Add(accessToken);
        }
    }

    public async ValueTask<string> CreateConversation()
    {
        var testUserAccount = TestAccounts[0];
        var ct = TestContext.Current.CancellationToken;

        var ownerId = testUserAccount.PublicId.ToBase64();

        return await fixture.App.WithHubConnectionsAsync(AccessTokens[..3], async hubConnections =>
        {
            var receiveNotificationsTasks = hubConnections
                .Select(hc => hc.ReceiveNotification())
                .ToArray();

            var command = new CreateConversationCommand(
                string.Empty,
                new CreateConversationCommandParams(),
                new CreateConversationCommandPayload(
                    OwnerId: ownerId,
                    ResourceCreatedAt: Faker.Date.SoonOffset().ToUnixTimeMilliseconds(),
                    InitialMemberIds: TestUserResourceIds,
                    GroupName: "TestGroupAlpha"
                )
            );

            var requestMessage = new HttpRequestMessage(HttpMethod.Post, CreateConversationPath)
            {
                Content = JsonContent.Create(
                    command,
                    options: SerializationUtils.SerializerOptions
                ),
                Headers = { { "Authorization", $"Bearer {AccessToken}" } },
            };

            //var receiveNotificationTask = ReceiveNotification();

            var response = await Client.SendAsync(requestMessage, ct);
            response.IsSuccessStatusCode.Should().BeTrue();
            //var notification = await receiveNotificationTask;

            var responseBody =
                await response.Content.ReadFromJsonAsync<CreateConversationCommandResponse>(
                    cancellationToken: ct
                );

            responseBody
                .Should()
                .Satisfy<CreateConversationCommandResponse>(commandResponse =>
                {
                    commandResponse.Id.Should().NotBeNull();
                    commandResponse.GroupId.Should().NotBeNull();
                });

            await Task.WhenAll(receiveNotificationsTasks);
            var notifications = receiveNotificationsTasks.Select(n => n.Result);

            notifications
                .Should()
                .AllSatisfy(notificationBody =>
                {
                    notificationBody
                        .Should()
                        .Satisfy<SingleItemNotificationBody>(body =>
                        {
                            body.ResourceName.Should().Be(nameof(Conversation));
                            body.ResourceId.Should().Be(responseBody.Id);
                        });
                });

            return responseBody.Id;
        });
    }

    public async ValueTask SendMessageAsync(string conversationId)
    {
        var idempotencyId = Faker.Random.Guid().ToBase64();
        var messageSentAt = Faker.Date.FutureOffset();
        var resourceCreatedAt = messageSentAt + TimeSpan.FromMilliseconds(12);
        var text = Faker.Lorem.Sentences(4);
        var sendMessageRequest = new SendMessageRequest(
            AccountId: "",
            Params: new SendMessageRequestParams.New(
                IdempotencyId: idempotencyId,
                SenderId: TestAccounts[0].Id.ToBase64(),
                ConversationId: conversationId,
                SentAt: messageSentAt.ToUnixTimeMilliseconds(),
                ParentId: null,
                resourceCreatedAt.ToUnixTimeMilliseconds()
            ),
            Payload: new SendMessageRequestPayload(text)
        );

        await fixture.App.WithHubConnectionsAsync(AccessTokens[..3], async hubConnections =>
        {
            var receiveNotificationTasks = hubConnections
                .Select(hc => hc.ReceiveNotification())
                .ToArray();

            var requestMessage = new HttpRequestMessage(HttpMethod.Post, SendMessagePath)
            {
                Content = JsonContent.Create(
                    sendMessageRequest,
                    options: SerializationUtils.SerializerOptions
                ),
                Headers = { Authorization = new AuthenticationHeaderValue("Bearer", AccessToken) },
            };

            var response = await Client.SendAsync(requestMessage);

            response.IsSuccessStatusCode.Should().BeTrue();

            await Task.WhenAll(receiveNotificationTasks);
            var receivedNotifications = receiveNotificationTasks.Select(task => task.Result);

            receivedNotifications
                .Should()
                .AllSatisfy(notificationBody =>
                {
                    notificationBody
                        .Should()
                        .Satisfy<SingleItemNotificationBody>(body =>
                        {
                            body.ResourceName.Should().Be(nameof(Message));
                            body.ResourceId.Should().NotBeNullOrEmpty();
                        });
                });
        });
    }

    public async ValueTask DisposeAsync()
    {
        GC.SuppressFinalize(this);
        Client.Dispose();
    }
}
