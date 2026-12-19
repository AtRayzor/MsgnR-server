using Mediator;
using MessageR.Server.Domain;
using MessageR.Server.Domain.AddressBook;
using MessengeR.Server.Services.Contacts.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Contacts.UseCases;

internal sealed class ContactsSearchRequestHandler(
    IReadRepository<MessageR.Server.Core.PersistenceModels.Account> readRepository
) : IRequestHandler<ContactsSearchRequestDto, UseCaseResult<IEnumerable<ContactQueryResponseDto>>>
{
    public async ValueTask<UseCaseResult<IEnumerable<ContactQueryResponseDto>>> Handle(
        ContactsSearchRequestDto request,
        CancellationToken cancellationToken
    )
    {
        try
        {
            var spec = ContactsSearchQuerySpec.CreateSpec(
                request.UserAccountId,
                request.SearchText,
                request.SearchType
            );

            return (await readRepository.ReadManyAsync(spec, cancellationToken)).ToDtos().ToList();
        }
        catch (OperationCanceledException)
        {
            throw;
        }
        catch (Exception e)
        {
            return e;
        }
    }
}
