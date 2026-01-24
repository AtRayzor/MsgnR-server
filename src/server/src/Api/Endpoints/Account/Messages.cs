namespace MessageR.Server.Api.Endpoints.Account;

public static class Messages
{
    extension(IEndpointRouteBuilder endpoints)
    {
        public IEndpointRouteBuilder MapAccountMessages()
        {
            var messages = endpoints.MapGroup("/accounts/messages");

            messages.MapPost(
                "/email-verification",
                () =>
                {
                    return Results.Ok();
                }
            );

            return endpoints;
        }
    }
}
