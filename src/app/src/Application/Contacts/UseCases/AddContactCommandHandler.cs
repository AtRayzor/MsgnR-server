using MessageR.Server.Domain.AddressBook;
using MessengeR.Server.Services.Contacts.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Contacts.UseCases;

internal class AddContactCommandHandler(IAddressBookRepository repository)
    : IUseCaseCommandHandler<AddContactCommandDto, AddContactCommandResponseDto>
{
    public async ValueTask<UseCaseResult<AddContactCommandResponseDto>> Handle(
        AddContactCommandDto command,
        CancellationToken cancellationToken
    )
    {
        if (await repository.GetByAccountId(command.AccountId) is not { } addressBook)
        {
            return UseCaseResult.Failure<AddContactCommandResponseDto>(
                "Not found.",
                statusCode: 404
            );
        }

        addressBook.AddContact(command.ContactId);
        await repository.StoreAsync(addressBook);

        return UseCaseResult.Success(
            new AddContactCommandResponseDto(
                command.ContactId,
                addressBook.Id,
                addressBook.OwnerResourceId
            )
        );
    }
}
