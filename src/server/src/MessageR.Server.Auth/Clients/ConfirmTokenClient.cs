using System.Text.Json;
using MessageR.Server.Auth.Models;
using MessageR.Server.Auth.Serialization;

namespace MessageR.Server.Auth.Clients;

public class EmailVerificationClient(HttpClient client)
{
    private static JsonSerializerOptions Options =>
        field ??= new(JsonSerializerDefaults.Web)
        {
            InferClosedTypePolymorphism = true,
            AllowOutOfOrderMetadataProperties = true,
        };

    public async ValueTask SendAsync(ConfirmTokenRequest request)
    {
        await client.PostAsJsonAsync("accounts/messages/action:confirm", request, options: Options);
    }
}
