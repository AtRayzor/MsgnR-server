using MessageR.Server.Domain.Accounts;

namespace MessageR.Server.Domain.AddressBook;

public interface IAddressBookRepository : IRepository<AddressBookRoot, AddressBookId>
{
    Task<AddressBookRoot?> GetByAccountId(UserAccountId id);
}
