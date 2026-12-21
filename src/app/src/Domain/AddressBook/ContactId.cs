using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.AddressBook;

public readonly record struct ContactId(Guid Value) : ITypeSafeId<Guid>;
