using System.Diagnostics;
using Mediator;
using MessageR.Server.Api.Hub;
using MessageR.Server.Api.Mappers;
using MessageR.Server.Api.Mappers.Accounts;
using MessageR.Server.Api.Models.Conversations;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Utils;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Conversation.Specs;
using MessageR.Server.Domain.UserConversations;
using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Endpoints.Conversations;

public static class ConversationEndpoints
{
    extension(IEndpointRouteBuilder endpoints)
    {
        public IEndpointRouteBuilder MapConversationEndpoints()
        {
            var conversationsGroup = endpoints.MapGroup("/conversations").RequireAuthorization();

            conversationsGroup.MapPost("/", CreateConversationHandler);
            conversationsGroup.MapGet("/{id}", QueryConversationHandler);
            conversationsGroup.MapGet("/{id}/messages", QueryConversationMessagesHandler);
            conversationsGroup.MapGet("/", QueryUserConversationsHandler);

            return endpoints;
        }
    }

    private static async Task<IResult> CreateConversationHandler(
        CreateConversationEndpointRequestModel model,
        [FromServices] IMediator mediator,
        [FromServices] NotificationService notificationService,
        CancellationToken ct
    )
    {
        Debug.Assert(model.Body.OwnerId is { Length: 22 }, "model.Body.OwnerId is { Length: 22}");
        var command = model.ToDto();
        var response = await mediator.Send(command, ct);

        if (!response.Success)
        {
            return Results.Problem(response.Error.ToProblemDetails());
        }

        if (model.Notify)
        {
            await notificationService.SendNotificationsAsync(response.Dto, command.MemberIds);
        }

        return Results.Json(
            CreateConversationEndpointResponseModel.FromDto(response.Dto),
            statusCode: 201
        );
    }

    private static async Task<IResult> QueryConversationHandler(
        [AsParameters] ConversationQueryEndpointModel model,
        [FromServices] IReadRepository<Conversation> repository,
        CancellationToken ct
    )
    {
        var spec = new ConversationQuerySpecification(
            ConversationId.FromBase64(model.ConversationId)
        );

        return await repository.ReadAsync(spec, ct) is { } readModel
            ? Results.Ok(ConversationQueryEndpointResponseModel.FromReadModel(readModel))
            : Results.Problem("The requested conversation does not exist.", statusCode: 404);
    }

    private static async Task<IResult> QueryConversationMessagesHandler(
        [AsParameters] MessagesQueryEndpointModel model,
        [FromServices] IReadRepository<Message> repository,
        CancellationToken ct
    )
    {
        var (skip, take) = model is { Start: > 0 and var s, Take: > 0 and var t }
            ? (s, t)
            : (-1, -1);
        var after = DateTimeOffset.FromUnixTimeMilliseconds(model.After ?? 0);

        var spec = new ConversationMessageQuerySpecification(
            ConversationId.FromBase64(model.ConversationId),
            after,
            skip,
            take
        );

        return await repository.ReadManyAsync(spec, ct) is { } readModels
            ? Results.Ok(MessagesQueryEndpointResponseModel.FromReadModels(readModels).ToArray())
            : Results.Problem(statusCode: 404);
    }

    private static async Task<IResult> QueryUserConversationsHandler(
        UserConversationsEndpointQueryModel model,
        [FromServices] IReadRepository<Core.PersistenceModels.Account> repository,
        CancellationToken ct
    )
    {
        var spec = UserConversationsQuerySpec.Create(
            UserConversationAccountId.FromBase64(model.AccountId)
        );

        return await repository.ReadManyFromAsync(spec, ct) is { } readModels
            ? Results.Ok(UserConversationsEndpointResponseModel.FromReadModels(readModels).ToList())
            : Results.Problem("The requested conversations could not be found.", statusCode: 404);
    }
}
