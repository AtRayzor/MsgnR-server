namespace AppHost;

public static class HostConfigurations
{
    public const int ServerApiPort = 5050;
    public const int ServerHubPort = 6055;
    public const int ClientPort = 3005;
    public static string ServerApiUrl => field ??= $"http://localhost:{ServerApiPort}";
    public static string ServerHubUrl => field ??= $"http://localhost:{ServerHubPort}";
    public static string ClientUrl => field ??= $"http://localhost:{ClientPort}";
}
