using Mediator;
using MessageR.Server.Domain;
using MessageR.Server.Domain.AddressBook;
using MessengeR.Server.Services.Contacts.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Contacts.UseCases;

public class ContactsQueryHandler(
    IReadRepository<MessageR.Server.Core.PersistenceModels.Account> repository
) : IRequestHandler<ContactsQueryDto, UseCaseResult<IEnumerable<ContactsQueryResponseDto>>>
{
    public async ValueTask<UseCaseResult<IEnumerable<ContactsQueryResponseDto>>> Handle(
        ContactsQueryDto request,
        CancellationToken cancellationToken
    )
    {
        var spec = new UserContactsQuerySpec();
        var responses = await repository.ReadManyAsync(spec, cancellationToken);

        return UseCaseResult.Success(
            responses.Select(r => new ContactsQueryResponseDto(r.Id, r.DisplayName, r.Email))
        );
    }
}
