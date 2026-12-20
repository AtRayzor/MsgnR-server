using JsonContent = MessageR.Server.Core.Values.JsonContent;

namespace MessageR.Server.Domain.Accounts;


public record AccountPreferencesReadModel(AccountResourceId Id, JsonContent Content)
    : IReadModel<AccountResourceId>;
