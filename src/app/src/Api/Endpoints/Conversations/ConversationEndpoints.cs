using Mediator;
using MessageR.Server.Api.Mappers;
using MessageR.Server.Api.Mappers.BulkQueries;
using MessageR.Server.Api.Models.BulkQueries;
using MessageR.Server.Api.Models.Conversations;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Utils;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Conversation.Specs;
using MessengeR.Server.Services.Conversations.DTOs;
using MessengeR.Server.Services.Result;
using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Endpoints.Conversations;

public static class ConversationEndpoints
{
    extension(IEndpointRouteBuilder endpoints)
    {
        public IEndpointRouteBuilder MapConversationEndpoints()
        {
            endpoints
                .MapPost("/conversation:create", CreateConversationHandler)
                .RequireAuthorization();
            endpoints
                .MapPost("/conversation:query", QueryConversationHandler)
                .RequireAuthorization();
            endpoints
                .MapPost("/conversations:bulk-query", BulkQueryConversationHandler)
                .RequireAuthorization();
            endpoints
                .MapPost("/conversations/members:bulk-query", BulkQueryGroupMembersHandler)
                .RequireAuthorization();

            return endpoints;
        }
    }

    private static async Task<IResult> CreateConversationHandler(
        CreateConversationCommand model,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) =>
        (await mediator.Send(model.ToDto(), ct))
            .Map(dto => CreateConversationCommandResponse.FromDto(dto))
            .ToResult();

    private static async Task<IResult> BulkQueryConversationHandler(
        BulkQuery bulkQuery,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) =>
        (await mediator.Send(bulkQuery.ToDto<ConversationId, ConversationsBulkQueryDto>(), ct))
            .Map(r => r.ToResponses())
            .ToResult();

    private static async Task<IResult> BulkQueryGroupMembersHandler(
        BulkQuery bulkQuery,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) =>
        (await mediator.Send(bulkQuery.ToDto<GroupMemberId, GroupMemberBulkQueryDto>(), ct))
            .Map(r => r.ToResponses())
            .ToResult();

    private static async Task<IResult> QueryConversationHandler(
        ConversationQuery query,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) => (await mediator.Send(query.ToDto(), ct)).Map(r => r.ToResponse()).ToResult();
}
