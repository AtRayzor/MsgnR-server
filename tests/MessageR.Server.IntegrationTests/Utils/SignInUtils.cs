using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.PersistenceModels;
using MessengeR.Server.Services.Account.DTOs;

namespace MessageR.Server.IntegrationTests.Utils;

public class SignInUtils
{
    public static async ValueTask<string> SignInAccountAsync(
        TestUser testUser,
        string installationId,
        HttpClient client
    )
    {
        var email = testUser.User.Email!;
        var signInIdentityRequest = new SignInRequest(
            new SignInParams(installationId),
            new SignInRequestPayload.IdentityStage(email)
        );
        var identityRequestMessage = new HttpRequestMessage(
            HttpMethod.Post,
            "/api/v1/auth/action:signin"
        )
        {
            Content = JsonContent.Create(
                signInIdentityRequest,
                options: SerializationUtils.SerializerOptions
            ),
        };

        if (await client.SendAsync(identityRequestMessage) is not { IsSuccessStatusCode: true })
        {
            throw new InvalidOperationException("The user's email address was invalid.");
        }

        var signInCredentialsRequest = new SignInRequest(
            new SignInParams(installationId),
            new SignInRequestPayload.CredentialsStage(email, testUser.Password)
        );

        var credentialsRequestMessage = new HttpRequestMessage(
            HttpMethod.Post,
            "/api/v1/auth/action:signin"
        )
        {
            Content = JsonContent.Create(
                signInCredentialsRequest,
                options: SerializationUtils.SerializerOptions
            ),
        };

        if (
            await client.SendAsync(credentialsRequestMessage)
            is not { IsSuccessStatusCode: true, Content: { } contentStream }
        )
        {
            throw new InvalidOperationException("The user's password was invalid.");
        }

        if (
            await contentStream.ReadFromJsonAsync<SignInResponse>()
            is not { RefreshToken: not null, AccessToken: { } accessToken }
        )
        {
            throw new InvalidOperationException("The returned model is not valid.");
        }

        return accessToken;
    }
}
