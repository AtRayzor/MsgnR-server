using MsgnR.Server.Core.PersistenceModels.Facets;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Abstractions;

namespace MsgnR.Server.Domain.Accounts;

public record UpdatedUserInfoReadModel(
    AccountResourceId Id,
    Email Email,
    Name Name,
    DisplayName DisplayName,
    PhoneNumber PhoneNumber,
    UserAvatarReadModel? AvatarPhoto,
    DateTimeOffset UpdatedAt,
    DateTimeOffset? ActivatedAt,
    DateTimeOffset? SuspendedAt,
    bool EmailConfirmed,
    bool EmailModified
) : IReadModel<AccountResourceId>, IAccountStatusesFacet;
