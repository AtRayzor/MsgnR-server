using MessageR.Server.Core.PersistenceModels.Facets;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.AddressBook;
using MessageR.Server.Domain.Image;

namespace MessageR.Server.Domain.Accounts.Specs;

public sealed record UserInfoReadModel(
    UserAccountId Id,
    AccountResourceId ResourceId,
    AddressBookId AddressBookId,
    UserProfileId? ProfileId,
    FallbackColor FallbackColor,
    Email Email,
    Name? Name,
    DisplayName? DisplayName,
    PhoneNumber? PhoneNumber,
    Birthdate? Birthdate,
    ImageReadModelBase<UserAvatarId>? AvatarPhoto,
    DateTimeOffset CreatedAt,
    DateTimeOffset? ActivatedAt,
    DateTimeOffset? SuspendedAt,
    bool EmailConfirmed,
    bool EmailModified
) : IReadModel<UserAccountId>, IAccountStatusesFacet;
