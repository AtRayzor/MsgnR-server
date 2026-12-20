using Mediator;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Domain;
using MessageR.Server.Domain.AddressBook;
using MessengeR.Server.Services.Contacts.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Contacts.UseCases;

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
