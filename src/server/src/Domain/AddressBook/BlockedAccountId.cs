using MessageR.Server.Core;

namespace MessageR.Server.Domain.AddressBook;

public readonly record struct BlockedAccountId(Guid Value) : ITypeSafeId<Guid>;
