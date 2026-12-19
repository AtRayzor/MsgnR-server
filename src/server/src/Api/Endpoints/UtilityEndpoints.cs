namespace MessageR.Server.Api.Endpoints;

public static class UtilityEndpoints
{
    extension(IEndpointRouteBuilder endpoints)
    {
        public IEndpointRouteBuilder MapUtilityEndpoints()
        {
            endpoints.MapGet("/connection-check", ConnectionCheckHandler);

#if DEBUG
            endpoints.MapGet("/connection:debug", ConnectionDebugHandler);
#endif

            return endpoints;
        }
    }

#if DEBUG
    public static Task<IResult> ConnectionDebugHandler()
    {
        return Task.FromResult(Results.Ok(new { Result = "Connection is active." }));
    }
#endif

    public static Task<IResult> ConnectionCheckHandler()
    {
        return Task.FromResult(Results.NoContent());
    }
}
