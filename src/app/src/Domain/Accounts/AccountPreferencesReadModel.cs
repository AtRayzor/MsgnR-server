using MsgnR.Server.Domain.Abstractions;
using JsonContent = MsgnR.Server.Core.Values.JsonContent;

namespace MsgnR.Server.Domain.Accounts;

public record AccountPreferencesReadModel(AccountResourceId Id, JsonContent Content)
    : IReadModel<AccountResourceId>;
