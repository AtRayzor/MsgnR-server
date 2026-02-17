using Mediator;
using MessageR.Server.Api.Mappers;
using MessageR.Server.Api.Models.AddressBook;
using MessageR.Server.Core.Utils;
using MessengeR.Server.Services.Contacts.DTOs;
using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Endpoints.AddressBook;

public static class ContactEndpoints
{
    extension(IEndpointRouteBuilder endpoints)
    {
        public IEndpointRouteBuilder MapContactsEndpoints()
        {
            endpoints.MapGet("/address-book/contacts", ContactsQueryHandler).RequireAuthorization();

            return endpoints;
        }
    }

    private static async Task<IResult> ContactsQueryHandler(
        [FromServices] IMediator mediator,
        CancellationToken ct
    )
    {
        var response = await mediator.Send(new ContactsQueryDto(), ct);

        return response.Success
            ? Results.Ok(
                response.Dto.Select(dto => new ContactsQueryEndpointResponseModel(
                    dto.Id.ToBase64(),
                    dto.Name.Value,
                    dto.Email.Value
                ))
            )
            : Results.Problem(response.Error.ToProblemDetails());
    }
}
