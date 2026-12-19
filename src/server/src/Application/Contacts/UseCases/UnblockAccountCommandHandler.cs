using Mediator;
using MessageR.Server.Domain.AddressBook;
using MessengeR.Server.Services.Contacts.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Contacts.UseCases;

internal class UnblockAccountCommandHandler(IAddressBookRepository repository)
    : ICommandHandler<UnblockAccountCommandDto, UseCaseResult<Unit>>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        UnblockAccountCommandDto command,
        CancellationToken cancellationToken
    )
    {
        if (await repository.GetByAccountId(command.AccountId) is not { } addressBook)
        {
            return UseCaseResult.Failure<Unit>("Not found.", statusCode: 404);
        }

        addressBook.UnblockAccount(command.BlockedAccountId);
        await repository.StoreAsync(addressBook);

        return UseCaseResult.Success(Unit.Value);
    }
}
