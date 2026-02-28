using System.Net;
using System.Net.Http.Json;
using AwesomeAssertions;
using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Api.Models.Conversations;
using MessageR.Server.Core.Utils;
using MessageR.Server.Infrastructure.Db;
using MessageR.Server.IntegrationTests.Utils;
using MessageR.Tools.TestUtils;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.DependencyInjection;
using Xunit.Sdk;

namespace MessageR.Server.IntegrationTests.Conversations;

public class ConversationEndpointsTests(AppHostFixture fixture)
    : IClassFixture<AppHostFixture>,
        IAsyncLifetime
{
    private const string BaseUrl = "/api/v1/conversations";
    private AccountDataContext AccountDataContext =>
        field ??= fixture.Services.GetRequiredService<AccountDataContext>();

    private ConversationDataContext ConversationDataContext =>
        field ??= fixture.Services.GetRequiredService<ConversationDataContext>();

    private AuthenticatedAccount Authenticated
    {
        get => field ?? throw new InvalidOperationException("No user has been authenticated.");
        set;
    }

    private string AuthorizationHeaderValue => field ??= $"Bearer {Authenticated.AccessToken}";

    [Fact]
    public async Task QueryUserConversations()
    {
        var ct = TestContext.Current.CancellationToken;
        using var client = fixture.CreateClient();

        var httpRequest = new HttpRequestMessage(HttpMethod.Get, $"{BaseUrl}")
        {
            Headers = { { nameof(HttpRequestHeader.Authorization), AuthorizationHeaderValue } },
        };

        var httpResponse = await client.SendAsync(httpRequest, ct);

        httpResponse.StatusCode.Should().Be(HttpStatusCode.OK);

        var body = await httpResponse.Content.ReadFromJsonAsync<
            IEnumerable<UserConversationsEndpointResponseModel>
        >(cancellationToken: ct);

        body.Should().HaveCountGreaterThan(0);
    }

    [Fact]
    public async Task QueryConversation()
    {
        var ct = TestContext.Current.CancellationToken;
        using var client = fixture.CreateClient();
        var conversation = ConversationDataContext.Conversations[0];
        var encodedConversationId = Base64Encoding.Base64Encode(conversation.Id);

        var httpRequest = new HttpRequestMessage(
            HttpMethod.Get,
            $"{BaseUrl}/{encodedConversationId}"
        )
        {
            Headers = { { nameof(HttpRequestHeader.Authorization), AuthorizationHeaderValue } },
        };

        var httpResponse = await client.SendAsync(httpRequest, ct);

        httpResponse.StatusCode.Should().Be(HttpStatusCode.OK);

        var body =
            await httpResponse.Content.ReadFromJsonAsync<ConversationQueryEndpointResponseModel>(
                cancellationToken: ct
            );

        body.Should().NotBeNull();
    }

    [Fact]
    public async Task QueryConversationMessages()
    {
        var ct = TestContext.Current.CancellationToken;
        using var client = fixture.CreateClient();
        var conversation = ConversationDataContext.Conversations[0];
        var encodedConversationId = Base64Encoding.Base64Encode(conversation.Id);

        var httpRequest = new HttpRequestMessage(
            HttpMethod.Get,
            $"{BaseUrl}/{encodedConversationId}/messages"
        )
        {
            Headers = { { nameof(HttpRequestHeader.Authorization), AuthorizationHeaderValue } },
        };

        var httpResponse = await client.SendAsync(httpRequest, ct);

        httpResponse.StatusCode.Should().Be(HttpStatusCode.OK);

        var body = await httpResponse.Content.ReadFromJsonAsync<
            IEnumerable<MessagesQueryEndpointResponseModel>
        >(cancellationToken: ct);

        body.Should().HaveCountGreaterThan(0);
    }

    [Fact]
    public async Task CreateConversation()
    {
        var ct = TestContext.Current.CancellationToken;
        using var client = fixture.CreateClient();
        var conversation = ConversationDataContext.Conversations[99];

        var model = new CreateConversationEndpointRequestBody(
            conversation.OwnerAccountId.ToBase64(),
            [.. conversation.MemberAccounts.Select(ma => ma.PublicId.ToBase64())],
            conversation.GroupName
        );

        var requestMessage = new HttpRequestMessage(HttpMethod.Post, $"{BaseUrl}")
        {
            Content = JsonContent.Create(model),
            Headers = { { nameof(HttpRequestHeader.Authorization), AuthorizationHeaderValue } },
        };

        var response = await client.SendAsync(requestMessage, ct);

        response.StatusCode.Should().Be(HttpStatusCode.Created);

        var body =
            await response.Content.ReadFromJsonAsync<CreateConversationEndpointResponseModel>(ct);

        body.Should().NotBeNull();

        var httpRequest = new HttpRequestMessage(HttpMethod.Get, $"{BaseUrl}/{body.Id}")
        {
            Headers = { { nameof(HttpRequestHeader.Authorization), AuthorizationHeaderValue } },
        };

        var httpResponse = await client.SendAsync(httpRequest, ct);

        httpResponse.StatusCode.Should().Be(HttpStatusCode.OK);

        var queryResponseBody =
            await httpResponse.Content.ReadFromJsonAsync<ConversationQueryEndpointResponseModel>(
                cancellationToken: ct
            );

        queryResponseBody.Should().NotBeNull();
        queryResponseBody.Id.Should().Be(body.Id);
    }

    public async ValueTask InitializeAsync()
    {
        Authenticated = await AuthenticUsersAsync();
    }

    public ValueTask DisposeAsync()
    {
        GC.SuppressFinalize(this);
        return ValueTask.CompletedTask;
    }

    private async Task<AuthenticatedAccount> AuthenticUsersAsync()
    {
        var ct = TestContext.Current.CancellationToken;
        using var client = fixture.CreateClient();
        var testUser = AccountDataContext.TestUsers[0];
        var account =
            AccountDataContext.Accounts.SingleOrDefault(a => a.UserId == testUser.User.Id)
            ?? throw new InvalidOperationException(
                $"No account was found for the user with id {testUser.User.Id}."
            );

        var singInModel = new SignInEndpointRequestModel(
            RefreshTokenReturnMethod.Body,
            AuthStage.Password,
            testUser.User.Email,
            testUser.Password
        );

        var base64AccountId = Base64Encoding.Base64Encode(account.Id);

        var response = await client.PostAsync(
            "/api/v1/signin",
            JsonContent.Create(singInModel),
            ct
        );
        var responseBody =
            await response.Content.ReadFromJsonAsync<SignInEndpointResponseModel>(
                cancellationToken: ct
            ) ?? throw FailException.ForFailure($"The user with the id {base64AccountId}");

        return new AuthenticatedAccount(
            base64AccountId,
            Base64Encoding.Base64Encode(account.PublicId),
            Base64Encoding.Base64Encode(testUser.User.Id),
            responseBody.AccessToken,
            testUser,
            account
        );
    }
}
