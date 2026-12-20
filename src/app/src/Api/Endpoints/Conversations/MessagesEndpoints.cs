using Mediator;
using MessageR.Server.Api.Mappers;
using MessageR.Server.Api.Mappers.BulkQueries;
using MessageR.Server.Api.Models.BulkQueries;
using MessageR.Server.Api.Models.Conversations;
using MessageR.Server.Core.Utils;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Conversations.DTOs;
using MessengeR.Server.Services.Conversations.Messages.DTOs;
using MessengeR.Server.Services.Conversations.Messages.UseCases;
using MessengeR.Server.Services.Result;
using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Endpoints.Conversations;

public static class MessagesEndpoints
{
    extension(IEndpointRouteBuilder endpoints)
    {
        public IEndpointRouteBuilder MapMessagesEndpoints()
        {
            var messagesGroup = endpoints.MapGroup("/conversations").RequireAuthorization();

            //messagesGroup.MapGet("/action:send", LatestMessagesHandler);
            messagesGroup.MapPost("/message:send", SendMessageHandler);
            messagesGroup.MapPost("/message:query", QueryMessageHandler);
            messagesGroup.MapPost("/messages:bulk-query", BulkQueryMessagesHandler);
            messagesGroup.MapPost("/messages:bulk-send", BulkSendMessagesHandler);
            messagesGroup.MapPost("/messages:soft-delete", SoftDeleteMessagesHandler);
            var reactionsGroup = messagesGroup.MapGroup("/messages");
            reactionsGroup
                .MapPost("/reaction:add", AddOrUpdateReactionHandler)
                .RequireAuthorization();
            reactionsGroup.MapDelete("/reaction:remove", RemoveReactionHandler);

            return endpoints;
        }
    }

    private static async Task<IResult> QueryMessageHandler(
        MessageQuery query,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) =>
        (await mediator.Send(query.ToDto()))
            .Map(dto => MessageQueryResponse.FromDto(dto))
            .ToResult();

    private static async Task<IResult> SendMessageHandler(
        SendMessageRequest command,
        [FromServices] IMediator mediator,
        HttpContext httpContext,
        CancellationToken ct
    ) => (await mediator.Send(command.ToDto(), ct)).ToResult();

    private static async Task<IResult> BulkSendMessagesHandler()
    {
        throw new NotImplementedException();
    }

    private static async Task<IResult> SoftDeleteMessagesHandler(
        SoftDeleteMessagesCommand command,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) => (await mediator.Send(command.ToDto(), ct)).ToResult();

    private static async Task<IResult> BulkQueryMessagesHandler(
        BulkQuery query,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) =>
        (await mediator.Send(query.ToDto<MessageId, BulkQueryMessagesDto>(), ct))
            .Map(dtos => MessageQueryResponse.FromDtos(dtos))
            .ToResult();

    private static async Task<IResult> AddOrUpdateReactionHandler(
        AddMessageReactionCommand model,
        [FromServices] IMediator mediator,
        CancellationToken ct
    )
    {
        /*var dto = model.ToDto();
        var response = await mediator.Send(dto, ct);

        if (response is { Success: false, Error: { } error })
        {
            return Results.Problem(error.ToProblemDetails());
        }

        var notification = new MessageReactionsNotificationMessage(
            MessageReactionAction.AddOrUpdate,
            dto.ReactorId.ToBase64(),
            dto.MessageId.ToBase64(),
            dto.Symbol.Value
        );

        return Results.NoContent();*/

        throw new NotImplementedException();
    }

    private static async Task<IResult> RemoveReactionHandler(
        RemoveMessageReactionCommand model,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) => (await mediator.Send(model.ToDto(), ct)).ToResult();
}
