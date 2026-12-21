using MsgnR.Server.Core.PersistenceModels.Facets;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.AddressBook;
using MsgnR.Server.Domain.Image;

namespace MsgnR.Server.Domain.Accounts.Specs;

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
