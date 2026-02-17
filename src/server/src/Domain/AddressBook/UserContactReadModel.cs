using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.AddressBook;

public sealed record UserContactReadModel(UserContactId Id, DisplayName DisplayName, Email Email)
    : IReadModel<UserContactId>;
