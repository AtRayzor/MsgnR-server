using MsgnR.Server.Domain.Accounts;

namespace MsgnR.Server.Domain.AddressBook;

public interface IAddressBookRepository : IRepository<AddressBookRoot, AddressBookId>
{
    Task<AddressBookRoot?> GetByAccountId(UserAccountId id);
}
