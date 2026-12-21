using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Domain;
using MsgnR.Server.Domain.AddressBook;
using MsgnR.Server.Services.Contacts.DTOs;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Contacts.UseCases;

internal class ContactQueryHandler(IReadRepository<AccountRelationship> readRepository)
    : IUseCaseQueryHandler<ContactQueryDto, ContactQueryResponseDto>
{
    public async ValueTask<UseCaseResult<ContactQueryResponseDto>> Handle(
        ContactQueryDto query,
        CancellationToken cancellationToken
    )
    {
        var spec = ContactQuerySpec.Create(query.AddressBookId, query.ContactId);

        return await readRepository.ReadAsync(spec, cancellationToken) is { } readModel
            ? UseCaseResult.Success(readModel.ToDto())
            : UseCaseResult.Failure<ContactQueryResponseDto>(
                "Failed to find any contacts for this address book.",
                statusCode: 404
            );
    }
}
