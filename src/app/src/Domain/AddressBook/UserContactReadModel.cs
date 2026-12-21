using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.Accounts;

namespace MsgnR.Server.Domain.AddressBook;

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
