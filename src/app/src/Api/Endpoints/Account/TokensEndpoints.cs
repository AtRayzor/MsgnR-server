using Mediator;
using MessageR.Server.Api.Mappers;
using MessageR.Server.Api.Mappers.Accounts;
using MessageR.Server.Api.Models.Accounts;
using MessengeR.Server.Services.Result;
using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Endpoints.Account;

public static class Tokens
{
    extension(IEndpointRouteBuilder endpoints)
    {
        public IEndpointRouteBuilder MapJwtEndpoints()
        {
            var tokensGroup = endpoints.MapGroup("/accounts/tokens");
            
            tokensGroup.MapPost(
                "/action:refresh",
                RefreshTokensRequestHandler
            );

            return endpoints;
        }
    }
    
    private static async Task<IResult> RefreshTokensRequestHandler(
        RefreshTokensRequest model,
        [FromServices] IMediator mediator,
        HttpContext context,
        CancellationToken ct
    ) => (await mediator.Send(model.ToDto(), ct))
        .Map(dto => RefreshTokensResponse.FromDto(dto))
        .ToResult();

}