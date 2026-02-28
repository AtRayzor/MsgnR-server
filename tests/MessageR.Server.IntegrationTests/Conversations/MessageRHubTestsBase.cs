using System.Net.Http.Json;
using AwesomeAssertions;
using MessageR.Server.Api.Hub;
using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Api.Models.HubMessages;
using MessageR.Server.Core.Utils;
using MessageR.Server.IntegrationTests.Utils;
using MessageR.Tools.TestUtils;
using Microsoft.AspNetCore.SignalR.Client;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.VisualStudio.Threading;
using Xunit.Sdk;

namespace MessageR.Server.IntegrationTests.Conversations;

public abstract class MessageRHubTestsBase(AppHostFixture fixture)
    : IClassFixture<AppHostFixture>,
        IAsyncLifetime
{
    protected abstract int AuthenticatedUserCount { get; }
    protected AccountDataContext AccountDataContext =>
        field ??= fixture.Services.GetRequiredService<AccountDataContext>();

    protected HttpClient Client => field ??= fixture.CreateClient();

    protected AppHostFixture Fixture => fixture;

    protected AuthenticatedAccount[] AuthenticatedAccounts
    {
        get =>
            field
            ?? throw new InvalidOperationException(
                "The authenticated accounts were not initialized."
            );
        private set;
    }

    protected async Task ConnectUsersToHubAsync(HubConnection[] hubConnections)
    {
        var ct = TestContext.Current.CancellationToken;

        foreach (var callback in hubConnections.Select(Func<Task> (hc) => () => hc.StartAsync(ct)))
        {
            await callback.Should().NotThrowAsync();
        }
    }

    protected async Task<ServerToClientMessage> SendGroupMessageAsync(
        string conversationId,
        HubConnection[] hubConnections
    )
    {
        var cts = CreateLinkedCts();
        var ct = cts.Token;
        ServerToClientMessage?[] userMessages =
        [
            .. Enumerable.Repeat<ServerToClientMessage?>(null, AuthenticatedUserCount),
        ];
        TaskCompletionSource[] completionSources =
        [
            .. Enumerable.Range(0, AuthenticatedUserCount).Select(_ => new TaskCompletionSource()),
        ];
        const string testMessage = "This is a test message.";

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
            null,
            conversationId,
            null,
            testMessage,
            DateTimeOffset.UtcNow.ToUnixTimeMilliseconds(),
            null
        );
        var sendTask = hubConnections[0]
            .SendAsync(nameof(MessageRHub.SendMessageAsync), clientMessage, cancellationToken: ct);

        cts.CancelAfter(int.MaxValue);
        await Task.WhenAll(
            [.. completionSources.Select(tcs => tcs.Task.WithCancellation(ct)), sendTask]
        );

        userMessages.Should().AllSatisfy(message => message.Should().NotBeNull());

        return userMessages[0]!;
    }

    protected async Task ConnectUsersToGroupAsync(string groupId, HubConnection[] hubConnections)
    {
        var cts = CreateLinkedCts();
        var ct = cts.Token;
        string?[] returnedGroupIds = [.. Enumerable.Repeat<string?>(null, AuthenticatedUserCount)];
        TaskCompletionSource[] completionSources =
        [
            .. Enumerable.Range(0, AuthenticatedUserCount).Select(_ => new TaskCompletionSource()),
        ];

        for (var i = 0; i < hubConnections.Length; i++)
        {
            var connection = hubConnections[i];
            var idx = i;

            connection.On(
                nameof(IMessageRClient.ConfirmAttachedToGroup),
                (string gId) =>
                {
                    returnedGroupIds[idx] = gId;
                    completionSources[idx].SetResult();
                    return Task.CompletedTask;
                }
            );
        }

        var attachTasks = hubConnections.Select(connection =>
            connection.InvokeAsync(nameof(MessageRHub.AttachAsync), groupId, cancellationToken: ct)
        );

        cts.CancelAfter(int.MaxValue);
        await Task.WhenAll(
            [.. completionSources.Select(tcs => tcs.Task.WithCancellation(ct)), .. attachTasks]
        );

        returnedGroupIds.Should().AllSatisfy(gId => gId.Should().NotBeNull());
    }

    protected async ValueTask DetachFromGroupAsync(string groupId, HubConnection[] hubConnections)
    {
        var ct = TestContext.Current.CancellationToken;

        foreach (
            var callback in hubConnections.Select(
                Func<Task> (hc) => () => hc.SendAsync(nameof(MessageRHub.DetachAsync), groupId, ct)
            )
        )
        {
            await callback.Should().NotThrowAsync();
        }
    }

    protected async ValueTask DisconnectAsync(HubConnection[] hubConnections)
    {
        var ct = TestContext.Current.CancellationToken;

        foreach (var callback in hubConnections.Select(Func<Task> (hc) => () => hc.StopAsync(ct)))
        {
            await callback.Should().NotThrowAsync();
        }
    }

    protected virtual ValueTask SetupAsync() => ValueTask.CompletedTask;

    public async ValueTask InitializeAsync()
    {
        AuthenticatedAccounts = await AuthenticateUsersAsync();
        await SetupAsync();
    }

    public async ValueTask DisposeAsync()
    {
        Client.Dispose();
        await fixture.DisposeAsync();
        GC.SuppressFinalize(this);
    }

    private async Task<AuthenticatedAccount[]> AuthenticateUsersAsync()
    {
        List<AuthenticatedAccount> authenticatedAccounts = [];

        foreach (var testUser in AccountDataContext.TestUsers.Take(AuthenticatedUserCount))
        {
            var account =
                AccountDataContext.Accounts.SingleOrDefault(a => a.UserId == testUser.User.Id)
                ?? throw FailException.ForFailure("No account was found for the given user.");

            var singInModel = new SignInEndpointRequestModel(
                RefreshTokenReturnMethod.Body,
                AuthStage.Password,
                testUser.User.Email,
                testUser.Password
            );

            var base64AccountId = Base64Encoding.Base64Encode(account.Id);

            var response = await Client.PostAsync(
                "/api/v1/signin",
                JsonContent.Create(singInModel)
            );
            var responseBody =
                await response.Content.ReadFromJsonAsync<SignInEndpointResponseModel>()
                ?? throw FailException.ForFailure($"The user with the id {base64AccountId}");

            authenticatedAccounts.Add(
                new AuthenticatedAccount(
                    base64AccountId,
                    Base64Encoding.Base64Encode(account.PublicId),
                    Base64Encoding.Base64Encode(testUser.User.Id),
                    responseBody.AccessToken,
                    testUser,
                    account
                )
            );
        }

        return [.. authenticatedAccounts];
    }

    protected HubConnection[] CreateHubConnections(int count = 2) =>
        [.. Enumerable.Range(0, count).Select(CreateHubConnection)];

    private HubConnection CreateHubConnection(int accountIndex)
    {
        var authenticateAccount = AuthenticatedAccounts[accountIndex];
        var url = $"{Client.BaseAddress}hub";
        var builder = new HubConnectionBuilder()
            .WithUrl(
                url,
                configureHttpConnection: options =>
                {
                    options.AccessTokenProvider = () =>
                        Task.FromResult<string?>(authenticateAccount.AccessToken);
                }
            )
            .WithAutomaticReconnect();

        return builder.Build();
    }

    protected CancellationTokenSource CreateLinkedCts() =>
        CancellationTokenSource.CreateLinkedTokenSource(TestContext.Current.CancellationToken);
}
