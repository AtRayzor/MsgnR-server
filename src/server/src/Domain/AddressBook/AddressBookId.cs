using MessageR.Server.Core;

namespace MessageR.Server.Domain.AddressBook;

public readonly record struct AddressBookId(Guid Value) : ITypeSafeId<Guid>;
