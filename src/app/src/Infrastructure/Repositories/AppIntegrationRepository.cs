using Microsoft.EntityFrameworkCore;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Infrastructure.Db;
using MsgnR.Server.Infrastructure.Extensions.Upsert;

namespace MsgnR.Server.Infrastructure.Repositories;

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

        await dbContext.RegisteredInstallations.AddOrUpdateAsync(entity, options =>
            options.ExcludeFromUpdate(e => new { e.Id, e.AccountId })
        );
    }

    public async ValueTask DeleteAsync(AppInstallationId id)
    {
        await dbContext.RegisteredInstallations.Where(e => e.Id == id.Value).ExecuteDeleteAsync();
    }
}
