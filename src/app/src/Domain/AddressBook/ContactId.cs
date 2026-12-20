using MessageR.Server.Core;

namespace MessageR.Server.Domain.AddressBook;

public readonly record struct ContactId(Guid Value) : ITypeSafeId<Guid>;