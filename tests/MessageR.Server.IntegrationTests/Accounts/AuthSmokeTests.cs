using System.Diagnostics.CodeAnalysis;
using System.Net.Http.Headers;
using AppHost;
using Aspire.Hosting;
using Aspire.Hosting.Testing;
using AwesomeAssertions;
using Bogus;
using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Utils;
using MessageR.Server.IntegrationTests.Utils;
using MessageR.Tools.TestUtils;

namespace MessageR.Server.IntegrationTests.Accounts;

public class AuthSmokeTests(AppHostFixture fixture)
    : IClassFixture<AppHostFixture>,
        IAsyncDisposable
{
    private DistributedApplication App => fixture.App;

    private TestData Data => field ??= new TestData();

    private HttpClient Client => field ??= App.CreateHttpClient(IntegrationNames.Server);

    [Fact]
    public async Task RunTest()
    {
        await RegisterUserIdentity();
        await RegisterUserCredentials();
        await SignInUserIdentity();
        var accessToken = await SignInUserCredentials();
        await SignOut(accessToken);
    }

    private async ValueTask RegisterUserIdentity()
    {
        var ct = TestContext.Current.CancellationToken;
        var request = new RegistrationRequest(
            new RegistrationRequestPayload.IdentityStage(Data.Email),
            new RegistrationRequestParams(""),
            new RegistrationMetadata()
        );
        var requestMessage = new HttpRequestMessage(HttpMethod.Post, TestRoutes.Registration)
        {
            Content = JsonContent.Create(request, options: SerializationUtils.SerializerOptions),
        };

        var response = await Client.SendAsync(requestMessage, ct);

        response.IsSuccessStatusCode.Should().BeTrue();
    }

    private async ValueTask RegisterUserCredentials()
    {
        var ct = TestContext.Current.CancellationToken;
        var request = new RegistrationRequest(
            new RegistrationRequestPayload.CredentialsStage(
                Data.Email,
                Data.Password,
                Data.Password
            ),
            new RegistrationRequestParams(""),
            new RegistrationMetadata()
        );
        var requestMessage = new HttpRequestMessage(HttpMethod.Post, TestRoutes.Registration)
        {
            Content = JsonContent.Create(request, options: SerializationUtils.SerializerOptions),
        };

        var response = await Client.SendAsync(requestMessage, ct);

        response.IsSuccessStatusCode.Should().BeTrue();
    }

    private async ValueTask SignInUserIdentity()
    {
        var ct = TestContext.Current.CancellationToken;
        var request = new SignInRequest(
            new SignInParams(Data.InstallationId),
            new SignInRequestPayload.IdentityStage(Data.Email)
        );
        var requestMessage = new HttpRequestMessage(HttpMethod.Post, TestRoutes.SignIn)
        {
            Content = JsonContent.Create(request, options: SerializationUtils.SerializerOptions),
        };

        var response = await Client.SendAsync(requestMessage, ct);

        response.IsSuccessStatusCode.Should().BeTrue();
    }

    private async ValueTask<string> SignInUserCredentials()
    {
        var ct = TestContext.Current.CancellationToken;
        var request = new SignInRequest(
            new SignInParams(Data.InstallationId),
            new SignInRequestPayload.CredentialsStage(Data.Email, Data.Password)
        );
        var requestMessage = new HttpRequestMessage(HttpMethod.Post, TestRoutes.SignIn)
        {
            Content = JsonContent.Create(request, options: SerializationUtils.SerializerOptions),
        };

        var response = await Client.SendAsync(requestMessage, ct);

        response.IsSuccessStatusCode.Should().BeTrue();

        var responseBody = await response.Content.ReadFromJsonAsync<SignInResponse>(
            options: SerializationUtils.SerializerOptions,
            cancellationToken: ct
        );

        responseBody
            .Should()
            .Satisfy<SignInResponse>(body =>
            {
                body.AccessToken.Should().NotBeNull();
                body.RefreshToken.Should().NotBeNull();
            });

        return responseBody.AccessToken;
    }

    private async ValueTask SignOut(string accessToken)
    {
        var requestMessage = new HttpRequestMessage(HttpMethod.Post, TestRoutes.SignOut)
        {
            Headers = { Authorization = new AuthenticationHeaderValue("Bearer", accessToken) },
        };

        var response = await Client.SendAsync(requestMessage);

        response.IsSuccessStatusCode.Should().BeTrue();
    }

    private class TestData
    {
        [StringSyntax("Regex")]
        private const string PasswordRegex = @"[A-Za-z\d!@#$%^&*]";

        public Faker Faker => field ??= new Faker { Random = new Randomizer(3251) };

        public string InstallationId => field ??= Faker.Random.Guid().ToBase64();

        public string Email => field ??= Faker.Internet.Email();

        public string Password =>
            field ??= Faker.Internet.Password(regexPattern: PasswordRegex, prefix: "x2!_");

        public string GivenName => field ??= Faker.Name.FirstName();

        public string FamilyName => field ??= Faker.Name.LastName();
    }

    public ValueTask DisposeAsync()
    {
        GC.SuppressFinalize(this);
        Client.Dispose();
        return ValueTask.CompletedTask;
    }
}

file static class TestRoutes
{
    private const string AuthBase = "/api/v1/auth/action:";
    public const string Registration = $"{AuthBase}register";
    public const string SignIn = $"{AuthBase}signin";
    public const string SignOut = $"{AuthBase}signout";
}
