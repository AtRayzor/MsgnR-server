namespace MessageR.Server.Api.Endpoints;

internal static class BaseEndpoints
{
    extension(IEndpointRouteBuilder endpoints)
    {
        public IEndpointRouteBuilder ApiEndpoints =>
            _apiBaseGroup ??= endpoints.MapGroup("/api/v1");
    }

    private static IEndpointRouteBuilder? _apiBaseGroup;
}
