using Mediator;
using MessageR.Server.Api.Mappers;
using MessageR.Server.Api.Mappers.AddressBook;
using MessageR.Server.Api.Models.AddressBook;
using MessengeR.Server.Services.Result;
using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Endpoints.AddressBook;

public static class ContactEndpoints
{
    extension(IEndpointRouteBuilder endpoints)
    {
        public IEndpointRouteBuilder MapContactsEndpoints()
        {
            var addressBookGroup = endpoints.MapGroup("/address-book");

            addressBookGroup.MapPost("/contact:query", ContactQueryHandler).RequireAuthorization();
            addressBookGroup
                .MapPost("/contacts:match", MatchContactQueryHandler)
                .RequireAuthorization();
            addressBookGroup
                .MapPost("/contacts:bulk-query", ContactsBulkQueryHandler)
                .RequireAuthorization();
            addressBookGroup
                .MapPost("/contact:add-or-update", AddOrUpdateContact)
                .RequireAuthorization();
            addressBookGroup.MapDelete("/contact:remove", DeleteContact).RequireAuthorization();
            addressBookGroup.MapPut("/user:block", BlockUserHandler).RequireAuthorization();
            addressBookGroup.MapDelete("/user:unblock", UnblockUserHandler).RequireAuthorization();
            addressBookGroup.MapPost("/users:search", ContactsSearchHandler).RequireAuthorization();

            return endpoints;
        }
    }

    private static async Task<IResult> MatchContactQueryHandler(
        MatchContactsQuery query,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) =>
        (await mediator.Send(query.ToDto(), ct))
            .Map(dtos => ContactsQueryResponse.FromDtos(dtos))
            .ToResult();

    private static async Task<IResult> ContactQueryHandler(
        ContactQuery query,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) =>
        (await mediator.Send(query.ToDto(), ct))
            .Map(dto => ContactsQueryResponse.FromDto(dto))
            .ToResult();

    private static async Task<IResult> ContactsBulkQueryHandler(
        ContactsBulkQuery query,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) =>
        (await mediator.Send(query.ToDto(), ct))
            .Map(dto => ContactsQueryResponse.FromDtos(dto))
            .ToResult();

    private static async Task<IResult> AddOrUpdateContact(
        AddContactCommand command,
        [FromServices] IMediator mediator,
        HttpContext context,
        CancellationToken ct
    ) => (await mediator.Send(command.ToDto(), ct)).ToResult();

    private static async Task<IResult> DeleteContact(
        RemoveContactCommand model,
        [FromServices] IMediator mediator
    )
    {
        throw new NotImplementedException();
    }

    public static async Task<IResult> BlockUserHandler(
        BlockUserCommand model,
        [FromServices] IMediator mediator
    )
    {
        throw new NotImplementedException();
    }

    public static async Task<IResult> UnblockUserHandler(
        UnblockUserCommand model,
        [FromServices] IMediator mediator
    )
    {
        throw new NotImplementedException();
    }

    private static async Task<IResult> ContactsSearchHandler(
        ContactsSearchQuery model,
        [FromServices] IMediator mediator,
        CancellationToken ct
    ) =>
        (await mediator.Send(model.ToDto(), ct))
            .Map(res => ContactsQueryResponse.FromDtos(res))
            .ToResult();
}
