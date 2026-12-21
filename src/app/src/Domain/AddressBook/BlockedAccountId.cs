using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.AddressBook;

public readonly record struct BlockedAccountId(Guid Value) : ITypeSafeId<Guid>;
