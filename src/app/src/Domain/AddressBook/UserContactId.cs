using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.AddressBook;

public readonly record struct UserContactId(Guid Value) : ITypeSafeId<Guid>;
