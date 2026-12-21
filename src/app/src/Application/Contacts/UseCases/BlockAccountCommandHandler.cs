using Mediator;
using MsgnR.Server.Domain.AddressBook;
using MsgnR.Server.Services.Contacts.DTOs;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Contacts.UseCases;

internal class BlockAccountCommandHandler(IAddressBookRepository repository)
    : ICommandHandler<BlockAccountCommandDto, UseCaseResult<Unit>>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        BlockAccountCommandDto command,
        CancellationToken cancellationToken
    )
    {
        if (await repository.GetByAccountId(command.AccountId) is not { } addressBook)
        {
            return UseCaseResult.Failure<Unit>("Not found.", statusCode: 404);
        }

        addressBook.BlockAccount(command.BlockedAccountId);
        await repository.StoreAsync(addressBook);

        return UseCaseResult.Success(Unit.Value);
    }
}
