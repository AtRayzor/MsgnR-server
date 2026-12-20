using MessageR.Server.Core.PersistenceModels.Facets;
using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Accounts;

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
