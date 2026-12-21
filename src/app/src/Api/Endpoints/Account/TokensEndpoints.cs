using Mediator;
using Microsoft.AspNetCore.Mvc;
using MsgnR.Server.Api.Mappers;
using MsgnR.Server.Api.Mappers.Accounts;
using MsgnR.Server.Api.Models.Accounts;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Api.Endpoints.Account;

public static class Tokens
{
    extension(IEndpointRouteBuilder endpoints)
    {
        public IEndpointRouteBuilder MapJwtEndpoints()
        {
            var tokensGroup = endpoints.MapGroup("/accounts/tokens");

            tokensGroup.MapPost("/action:refresh", RefreshTokensRequestHandler);

            return endpoints;
        }
    }

    private static async Task<IResult> RefreshTokensRequestHandler(
        RefreshTokensRequest model,
        [FromServices] IMediator mediator,
        HttpContext context,
        CancellationToken ct
    ) =>
        (await mediator.Send(model.ToDto(), ct))
            .Map(dto => RefreshTokensResponse.FromDto(dto))
            .ToResult();
}
