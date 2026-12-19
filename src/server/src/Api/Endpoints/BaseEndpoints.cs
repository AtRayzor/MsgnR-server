namespace MessageR.Server.Api.Endpoints;

internal static class BaseEndpoints
{
    extension(IEndpointRouteBuilder endpoints)
    {
        public IEndpointRouteBuilder MapApiGroup()
        {
            return (RouteGroupBuilder)endpoints.MapGroup("/api/v1");
        }
    }
}
