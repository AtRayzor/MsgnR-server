using Mediator;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Domain;
using MsgnR.Server.Domain.AddressBook;
using MsgnR.Server.Services.Contacts.DTOs;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Contacts.UseCases;

public class ContactsQueryHandler(IReadRepository<AccountRelationship> repository)
    : IRequestHandler<ContactsQueryDto, UseCaseResult<IEnumerable<ContactQueryResponseDto>>>
{
    public async ValueTask<UseCaseResult<IEnumerable<ContactQueryResponseDto>>> Handle(
        ContactsQueryDto request,
        CancellationToken cancellationToken
    )
    {
        var spec = ContactQuerySpec.Create(request.AccountId);
        var responses = await repository.ReadManyAsync(spec, cancellationToken);

        return UseCaseResult.Success(responses.ToDtos());
    }
}
