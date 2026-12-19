using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Installation;
using MessageR.Server.Infrastructure.Db;
using MessageR.Server.Infrastructure.Extensions.Upsert;
using Microsoft.EntityFrameworkCore;

namespace MessageR.Server.Infrastructure.Repositories;

internal class AppIntegrationRepository(MessageRDbContext dbContext) : IAppInstallationRepository
{
    public async ValueTask<AppInstallation?> GetAsync(AppInstallationId id)
    {
        return
            await dbContext
                .RegisteredInstallations.Select(e => new
                {
                    e.Id,
                    e.AccountId,
                    e.InstallationId,
                })
                .SingleOrDefaultAsync()
                is {
                    Id: var queriedId,
                    AccountId: var accountId,
                    InstallationId: { } installationId
                }
            ? new AppInstallation(AppInstallationId.Create(queriedId))
            {
                DeviceAccountId = UserAccountId.Create(accountId),
                ClientId = AppInstallationClientId.CreateValue(installationId),
            }
            : null;
    }

    public async ValueTask StoreAsync(AppInstallation aggregateRoot)
    {
        var entity = new RegisteredInstallation
        {
            Id = aggregateRoot.Id.Value,
            AccountId = aggregateRoot.DeviceAccountId.Value,
            InstallationId = aggregateRoot.ClientId.Value,
        };

        await dbContext.RegisteredInstallations.AddOrUpdateAsync(
            entity,
            options => options.ExcludeFromUpdate(e => new { e.Id, e.AccountId })
        );
    }

    public async ValueTask DeleteAsync(AppInstallationId id)
    {
        await dbContext.RegisteredInstallations.Where(e => e.Id == id.Value).ExecuteDeleteAsync();
    }
}
