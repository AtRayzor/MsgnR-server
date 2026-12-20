using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Domain;
using MessageR.Server.Domain.AddressBook;
using MessengeR.Server.Services.Contacts.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Contacts.UseCases;

public class ContactsBulkQueryHandler(IReadRepository<AccountRelationship> readRepository)
    : IUseCaseQueryHandler<ContactsBulkQueryDto, IEnumerable<ContactQueryResponseDto>>
{
    public async ValueTask<UseCaseResult<IEnumerable<ContactQueryResponseDto>>> Handle(
        ContactsBulkQueryDto query,
        CancellationToken cancellationToken
    )
    {
        try
        {
            var spec = ContactQuerySpec.Create(query.AccountResourceId, query.AfterTime);

            return UseCaseResult.Success(
                (await readRepository.ReadManyAsync(spec, cancellationToken)).ToDtos()
            );
        }
        catch (Exception e)
        {
            return e;
        }
    }
}
