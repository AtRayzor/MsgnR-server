using Mediator;
using MsgnR.Server.Domain;
using MsgnR.Server.Domain.AddressBook;
using MsgnR.Server.Services.Contacts.DTOs;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Contacts.UseCases;

internal sealed class ContactsSearchRequestHandler(
    IReadRepository<Core.PersistenceModels.Account> readRepository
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
