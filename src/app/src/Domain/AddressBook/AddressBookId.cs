using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.AddressBook;

public readonly record struct AddressBookId(Guid Value) : ITypeSafeId<Guid>;
