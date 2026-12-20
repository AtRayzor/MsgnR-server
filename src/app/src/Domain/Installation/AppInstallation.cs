using MessageR.Server.Core;
using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Accounts;

public readonly record struct AppInstallationId(Guid Value) : ITypeSafeId<Guid>;

public readonly record struct AppInstallationClientId(string Value) : ISimpleValue<string>;

public sealed class AppInstallation(AppInstallationId id) : AggregateRoot<AppInstallationId>(id)
{
    public AppInstallationClientId ClientId { get; set; }

    public UserAccountId DeviceAccountId { get; init; }

    public static AppInstallation New(UserAccountId accountId, AppInstallationClientId clientId) =>
        new AppInstallation(AppInstallationId.New())
        {
            DeviceAccountId = accountId,
            ClientId = clientId,
        };
}
