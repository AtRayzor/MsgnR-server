using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;

namespace MessageR.Server.Domain.AddressBook;

public sealed record UserContactReadModel(
    UserContactId Id,
    AccountResourceId ResourceId,
    AddressBookId AddressBookId,
    Name Name,
    DisplayName DisplayName,
    Email Email,
    FallbackColor FallbackColor,
    ContactAvatarReadModel? AvatarImage,
    PhoneNumber PhoneNumber
) : IReadModel<UserContactId>;
