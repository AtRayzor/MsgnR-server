using System.Net.Http.Headers;
using System.Net.ServerSentEvents;
using System.Runtime.CompilerServices;
using System.Threading.Channels;
using Mediator;
using MessageR.Server.Api.Auth;
using MessageR.Server.Api.Mappers;
using MessageR.Server.Api.Mappers.Accounts;
using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Account.Messaging;
using Microsoft.AspNetCore.Http.HttpResults;
using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Endpoints.Account;

public static class AuthEndpoints
{
    extension(IEndpointRouteBuilder endpoints)
    {
        public IEndpointRouteBuilder MapAuthEndpoints()
        {
            endpoints.MapPost("/signin", SignInHandler);
            endpoints.MapPost("/signout", SignOutHandler).RequireAuthorization();
            endpoints.MapPost("/registration", RegisterHandler);
            endpoints.MapPost("/accounts/messages/confirmation/{kind}", ConfirmTokenHandler);
            endpoints.MapPost("/accounts/profiles", CreateProfileHandler);
            endpoints.MapGet("/accounts/messages/events", AccountMessageEventHandler);
            endpoints.MapPost("/accounts/tokens", RefreshTokensRequestHandler);
            endpoints.MapGet("/accounts/info", FetchUserInfoHandler).RequireAuthorization();

            return endpoints;
        }
    }

    private static async Task<IResult> SignInHandler(
        [FromBody] SignInEndpointRequestModel requestModel,
        [FromServices] IMediator mediator,
        HttpContext context
    )
    {
        switch (requestModel.Stage)
        {
            case AuthStage.Identity:
            {
                if (requestModel.Email is not { } email)
                {
                    return Results.Problem(detail: "Email is required.");
                }

                var response = await mediator.Send(
                    new CheckForUserByEmailRequestDto(Email.CreateValue(email))
                );

                if (!response.Success)
                {
                    return Results.Problem(response.Error.ToProblemDetails());
                }

                var serialized = Base64Serializer.Serialize(response);
                context.Response.Cookies.AppendSignInDataCookie(serialized);

                return Results.Accepted();
            }
            case AuthStage.Password:
            {
                var response = await mediator.Send(requestModel.ToDto());

                if (!response.Success)
                {
                    return Results.Problem(response.Error.ToProblemDetails());
                }

                if (requestModel.RefreshTokenReturnMethod is not RefreshTokenReturnMethod.Cookie)
                {
                    return Results.Ok(SignInEndpointResponseModel.FromDto(response.Dto, true));
                }

                context.Response.Cookies.DeleteSignInDataCookie();
                context.Response.Cookies.AppendRefreshToken(response.Dto.RefreshToken.Value);

                return Results.Ok(SignInEndpointResponseModel.FromDto(response.Dto));
            }
            default:
                return Results.Problem(statusCode: 400, detail: "Invalid stage.");
        }
    }

    private static async Task<IResult> RegisterHandler(
        [FromBody] RegisterEndpointRequestModel requestModel,
        [FromServices] IMediator mediator,
        HttpContext context
    )
    {
        switch (requestModel.Stage)
        {
            case AuthStage.Identity:
            {
                if (requestModel.Email is not { } email)
                {
                    return Results.Problem(detail: "Email is required.");
                }

                var serializedData = Base64Serializer.Serialize(requestModel);
                context.Response.Cookies.AppendRegistrationDataCookie(serializedData);

                return Results.Accepted();
            }
            case AuthStage.Password:
            {
                var requestDto = requestModel.ToDto();
                var response = await mediator.Send(requestDto);

                if (!response.Success)
                {
                    return Results.Problem(response.Error.ToProblemDetails());
                }

                context.Response.Cookies.DeleteRegistrationDataCookie();
                await mediator.Send(
                    new SendEmailMessageRequestDto(
                        requestDto.Email,
                        AccountEmailMessageKind.Verification
                    )
                );

                return Results.NoContent();
            }
            default:
                return Results.Problem(statusCode: 400, detail: "Invalid stage.");
        }
    }

    private static async Task<IResult> ConfirmTokenHandler(
        [AsParameters] ConfirmTokenEndpointModel model,
        [FromServices] IMediator mediator,
        CancellationToken ct
    )
    {
        if (model.ToDto() is not { } dto)
        {
            return Results.Problem(statusCode: 400);
        }

        var response = await mediator.Send(dto, ct);

        if (!response.Success)
        {
            return Results.Problem(response.Error.ToProblemDetails());
        }

        var emailUpdateResponse = await mediator.Send(
            new UpdateEmailVarificationRequestDto(dto.Email),
            ct
        );

        return emailUpdateResponse.Success
            ? Results.NoContent()
            : Results.Problem(emailUpdateResponse.Error.ToProblemDetails());
    }

    private static async Task<IResult> CreateProfileHandler(
        CreateProfileEndpointRequestModel model,
        IMediator mediator,
        CancellationToken ct
    )
    {
        var result = await mediator.Send(model.ToDto(), ct);

        return result.Success
            ? Results.Ok(result.Dto)
            : Results.Problem(result.Error.ToProblemDetails());
    }

    private static ServerSentEventsResult<MessageEvent?> AccountMessageEventHandler(
        [FromServices] ChannelReader<MessageEvent?> channelReader,
        [FromServices] ChannelWriter<MessageEvent?> channelWriter,
        CancellationToken ct
    )
    {
        var items = channelReader.ReadAllAsync(ct).Select(CreateSseItem);

        _ = Task.Run(GeneratePing, ct);

        return TypedResults.ServerSentEvents(items);

        SseItem<MessageEvent?> CreateSseItem(MessageEvent? messageEvent) =>
            messageEvent is not null
                ? new SseItem<MessageEvent?>(messageEvent, eventType: "message")
                : new SseItem<MessageEvent?>(null, "ping");

        async Task GeneratePing()
        {
            while (!ct.IsCancellationRequested)
            {
                await channelWriter.WriteAsync(null, ct);
                await Task.Delay(15000, ct);
            }
        }
    }

    private static async Task<IResult> RefreshTokensRequestHandler(
        RefreshTokensEndpointRequestModel model,
        [FromServices] IMediator mediator,
        HttpContext context,
        CancellationToken ct
    )
    {
        var response = await mediator.Send(
            new RefreshTokensRequestDto(SecurityToken.CreateValue(model.RefreshToken)),
            ct
        );

        if (!response.Success)
        {
            return Results.Problem(response.Error.ToProblemDetails());
        }

        if (model.RefreshTokenReturnMethod is RefreshTokenReturnMethod.Body)
        {
            return Results.Ok(
                new RefreshTokensEndpointResponseModel(
                    response.Dto.AccessToken.Value,
                    response.Dto.RefreshToken.Value
                )
            );
        }

        context.Response.Cookies.AppendRefreshToken(response.Dto.RefreshToken.Value);

        return Results.Ok(new RefreshTokensEndpointResponseModel(response.Dto.AccessToken.Value));
    }

    private static async Task<IResult> FetchUserInfoHandler(
        FetchUserInfoEndpointRequestModel model,
        [FromServices] IMediator mediator,
        CancellationToken ct
    )
    {
        var response = await mediator.Send(
            new FetchUserInfoRequestDto(UserAccountId.FromBase64(model.AccountId)),
            ct
        );

        return response.Success
            ? Results.Ok(FetchUserInfoEndpointResponseModel.FromDto(response.Dto))
            : Results.Problem(response.Error.ToProblemDetails());
    }

    private static async Task<IResult> SignOutHandler(
        SignOutEndpointRequestModel model,
        [FromServices] IMediator mediator,
        HttpContext context,
        CancellationToken ct
    )
    {
        var response = await mediator.Send(
            new SignOutRequestDto(UserAccountId.FromBase64(model.AccountId)),
            ct
        );

        if (!response.Success)
        {
            return Results.Problem(response.Error.ToProblemDetails());
        }

        context.Response.Cookies.DeleteRefreshToken();

        return Results.NoContent();
    }
}
