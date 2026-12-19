using System.Text.Json.Nodes;
using FirebaseAdmin;
using FirebaseAdmin.Messaging;
using Google.Apis.Auth.OAuth2;
using MessengeR.Server.Services.Notifications;
using JsonSerializer = System.Text.Json.JsonSerializer;

namespace MessageR.Server.Infrastructure.Notifications;

internal sealed class NotificationService : INotificationService
{
    private FirebaseApp App
    {
        get =>
            field
            ?? throw new InvalidOperationException("The FirebaseApp has not been initialized.");
        set;
    }

    public async Task InitializeAsync(CancellationToken ct = default)
    {
        App = await CreateFirebaseApp(ct);
    }

    public async Task SendNotificationAsync(
        NotificationRequest request,
        CancellationToken ct = default
    )
    {
        var messaging = FirebaseMessaging.GetMessaging(App);
        var data =
            (JsonSerializer.SerializeToNode(request.Body) as JsonObject)?.ToDictionary(
                pair => pair.Key,
                pair => pair.Value?.ToJsonString()
            )
            ?? throw new InvalidOperationException(
                $"The notification request of type '{request.Body.GetType().Name}' could not be serialized."
            );

        var message = new MulticastMessage
        {
            Android = { Priority = Priority.High },
            Data = data,
            Fids = request.Fids,
        };
        await messaging.SendEachForMulticastAsync(message, ct);
    }

    private static async ValueTask<FirebaseApp> CreateFirebaseApp(CancellationToken ct = default) =>
        FirebaseApp.Create(
            new AppOptions
            {
                Credential = await GoogleCredential.GetApplicationDefaultAsync(ct),
                ProjectId = "messager",
            }
        );
}
