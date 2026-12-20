using System.Net.ServerSentEvents;
using Mediator;
using MessageR.Server.Api.Mappers;
using MessageR.Server.Api.Mappers.Accounts;
using MessageR.Server.Api.Models.Accounts;
using MessengeR.Server.Services.Account.Messaging;
using MessengeR.Server.Services.Result;
using Microsoft.AspNetCore.Http.HttpResults;
using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Endpoints.Account;

public static class AccountEndpoints
{
    extension(IEndpointRouteBuilder endpoints)
    {
        public IEndpointRouteBuilder MapAccountEndpoints()
        {
            var accountsGroup = endpoints.MapGroup("/accounts");

            accountsGroup
                .MapPost("/installations/action:register", CreateInstallationHandler)
                .RequireAuthorization();
            accountsGroup.MapPost("/messages/action:confirm", ConfirmTokenHandler);
            accountsGroup
                .MapPost("/profiles/data:create", CreateOrUpdateProfileHandler)
                .RequireAuthorization();
            accountsGroup
                .MapPost("/profiles/data:update", UpdateProfileHandler)
                .RequireAuthorization();
            accountsGroup
                .MapGet("/new:query", NewUserInfoQueryEndpointHandler)
                .RequireAuthorization();
            accountsGroup
                .MapGet("/updated:query", UpdatedUserInfoQueryEndpointHandler)
                .RequireAuthorization();

            accountsGroup
                .MapPost("/preferences/data:store", StorePreferencesEndpointHandler)
                .RequireAuthorization();
            accountsGroup
                .MapGet("/preferences/data:query", FetchPreferencesEndpointHandler)
                .RequireAuthorization();
            accountsGroup
                .MapPost("/credentials/action:update", UpdateCredentialsEndpointHandler)
                .RequireAuthorization();
            accountsGroup
                .MapPost("/action:verify", UpdateEmailVerificationStatusHandler)
                .RequireAuthorization();

            return endpoints;
        }
    }

    private static async Task<IResult> CreateInstallationHandler(
        RegisterInstallationRequest request,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) => (await mediator.Send(request.ToDto(), ct)).ToResult();

    private static async Task<IResult> FetchPreferencesEndpointHandler(
        AccountPreferencesQuery model,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) =>
        (await mediator.Send(model.ToDto(), ct))
            .Map(dto => AccountPreferencesQueryResponse.FromDto(dto))
            .ToResult();

    private static async Task<IResult> StorePreferencesEndpointHandler(
        StorePreferencesCommand model,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) => (await mediator.Send(model.ToDto(), ct)).ToResult();

    private static async Task<IResult> NewUserInfoQueryEndpointHandler(
        NewUserInfoQuery model,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) =>
        (await mediator.Send(model.ToDto(), ct))
            .Map(dto => NewUserInfoQueryResponse.FromDto(dto))
            .ToResult();

    private static async Task<IResult> UpdatedUserInfoQueryEndpointHandler(
        UpdateUserInfosQuery model,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) =>
        (await mediator.Send(model.ToDto(), ct))
            .Map(dto => UpdatedUserInfoQueryResponse.FromDto(dto))
            .ToResult();

    private static async Task<IResult> ConfirmTokenHandler(
        ConfirmTokenRequest model,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) => (await mediator.Send(model.ToDto(), ct)).ToResult();

    private static async Task<IResult> UpdateProfileHandler(
        UpdateProfileCommand model,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) => (await mediator.Send(model.ToUpdateDto(), ct)).ToResult();

    private static async Task<IResult> UpdateCredentialsEndpointHandler(
        UpdateCredentialsCommand model,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) => (await mediator.Send(model.ToDto(), ct)).ToResult();

    private static async Task<IResult> CreateOrUpdateProfileHandler(
        CreateProfileCommand model,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) =>
        // TODO: Map result.
        (await mediator.Send(model.ToCreateDto(), ct))
            .Map(dto => dto)
            .ToResult();

    private static async Task<IResult> SetProfilePhotoHandler(
        UploadProfileAvatarCommand model,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) => (await mediator.Send(model.ToDto(), ct)).ToResult();

    private static async Task<IResult> UpdateEmailVerificationStatusHandler(
        UpdateEmailVerificationStatusRequest request,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) => (await mediator.Send(request.ToDto(), ct)).ToResult();
}
