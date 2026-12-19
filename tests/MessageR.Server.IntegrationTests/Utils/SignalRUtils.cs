using System.Text.Json;
using AppHost;
using Aspire.Hosting;
using MessageR.Server.Api.Hub;
using MessengeR.Server.Services.Notifications;
using Microsoft.AspNetCore.SignalR.Client;
using Microsoft.Extensions.DependencyInjection;

namespace MessageR.Server.IntegrationTests.Utils;

public static class SignalRUtils
{
    extension(DistributedApplication app)
    {
        public HubConnection CreateHubConnection(
            string resourceName,
            string route,
            string accessToken
        )
        {
            var resourceUrl = app.GetEndpointUrl(resourceName);

            return BuildHubConnection($"{resourceUrl}{route}", accessToken);
        }

        public async Task<HubConnection> ConnectToHub(string accessToken)
        {
            var connection = app.CreateHubConnection(
                IntegrationNames.Server,
                "/hub",
                accessToken
            );

            await connection.StartAsync();

            return connection;
        }

        public async ValueTask WithHubConnectionsAsync(
            IEnumerable<string> accessTokens,
            Func<HubConnection[], ValueTask> func
        ) => await WithHubConnectionsAsync(
            async () =>
            {
                var hubConnectionTasks =
                    accessTokens
                        .Select(at => app.ConnectToHub(at))
                        .ToArray();
                await Task.WhenAll(hubConnectionTasks);

                return hubConnectionTasks.Select(task => task.Result);
            },
            func
        );

        public async ValueTask<T> WithHubConnectionsAsync<T>(
            IEnumerable<string> accessTokens,
            Func<HubConnection[], ValueTask<T>> func
        ) => await WithHubConnectionsAsync(
            async () =>
            {
                var hubConnectionTasks =
                    accessTokens
                        .Select(at => app.ConnectToHub(at))
                        .ToArray();
                await Task.WhenAll(hubConnectionTasks);

                return hubConnectionTasks.Select(task => task.Result);
            },
            func
        );
    }

    public static async ValueTask WithHubConnectionsAsync(
        Func<ValueTask<IEnumerable<HubConnection>>> factory,
        Func<HubConnection[], ValueTask> func
    )
    {
        HubConnection[] hubConnections = [.. await factory()];

        try
        {
            await func(hubConnections);
        }
        finally
        {
            foreach (var connection in hubConnections)
            {
                await connection.DisposeAsync();
            }
        }
    }

    public static async ValueTask<T> WithHubConnectionsAsync<T>(
        Func<ValueTask<IEnumerable<HubConnection>>> factory,
        Func<HubConnection[], ValueTask<T>> func
    )
    {
        HubConnection[] hubConnections = [.. await factory()];

        try
        {
            return await func(hubConnections);
        }
        finally
        {
            foreach (var connection in hubConnections)
            {
                await connection.DisposeAsync();
            }
        }
    }

    extension(HubConnection hubConnection)
    {
        public async Task ConnectAsync()
        {
            if (hubConnection.State is not HubConnectionState.Disconnected)
            {
                return;
            }
            
            await hubConnection.StartAsync();
        }

        public Task<NotificationBody?> ReceiveNotification()
        {
            var tcs = new TaskCompletionSource<NotificationBody?>();

            hubConnection.On<NotificationBody, string>(
                nameof(IMessageRClient.ReceiveNotificationAsync),
                Receive
            );

            return ConnectAndReceive();


            async Task<NotificationBody?> ConnectAndReceive()
            {
                await hubConnection.ConnectAsync();

                return await tcs.Task;
            }


            string Receive(NotificationBody notification)
            {
                try
                {
                    return notification.NotificationId;
                }
                finally
                {
                    tcs.SetResult(notification);
                }
            }
        }
    }

    private static HubConnection BuildHubConnection(
        string url,
        string accessToken
    ) =>
        new HubConnectionBuilder()
            .WithUrl(
                url,
                opt =>
                {
                    opt.AccessTokenProvider = () =>
                        Task.FromResult<string?>(accessToken);
                }
            )
            .WithAutomaticReconnect()
            .AddJsonProtocol(opt =>
                {
                    opt.PayloadSerializerOptions =
                        new JsonSerializerOptions(JsonSerializerDefaults.Web)
                        {
                            InferClosedTypePolymorphism = true,
                            AllowOutOfOrderMetadataProperties = true,
                        };
                }
            )
            .Build();
}