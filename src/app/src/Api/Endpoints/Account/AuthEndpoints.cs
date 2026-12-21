using Mediator;
using Microsoft.AspNetCore.Mvc;
using MsgnR.Server.Api.Mappers;
using MsgnR.Server.Api.Mappers.Accounts;
using MsgnR.Server.Api.Models.Accounts;

namespace MsgnR.Server.Api.Endpoints.Account;

public static class AuthEndpoints
{
    extension(IEndpointRouteBuilder endpoints)
    {
        public IEndpointRouteBuilder MapAuthEndpoints()
        {
            var authEndpoints = endpoints.MapGroup("/auth");
            authEndpoints.MapPost("/action:signin", SignInHandler);
            authEndpoints.MapPost("/action:signout", SignOutHandler).RequireAuthorization();
            authEndpoints.MapPost("/action:register", RegisterHandler);

            return endpoints;
        }
    }

    private static async Task<IResult> SignInHandler(
        SignInRequest request,
        [FromServices] IMediator mediator,
        HttpContext context
    )
    {
        return (await mediator.Send(request.ToDto())).BindToResult(dto => dto.ToResult());
    }

    private static async Task<IResult> RegisterHandler(
        RegistrationRequest request,
        [FromServices] IMediator mediator,
        HttpContext context
    ) => (await mediator.Send(request.ToDto())).ToResult();

    private static async Task<IResult> SignOutHandler(
        SignOutRequest model,
        [FromServices] IMediator mediator,
        HttpContext context,
        CancellationToken ct
    ) => (await mediator.Send(model.ToDto(), ct)).ToResult();
}
