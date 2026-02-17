using System.Reflection;
using Aspire.Hosting.ApplicationModel;
using MessageR.Server.Infrastructure.Db;
using Xunit;

namespace MessageR.Tools.TestUtils;

public class DbSetup<TDataContext>(MessageRDbContext dbContext, TDataContext dataContext)
{
    public async Task SeedAsync(CancellationToken ct = default)
    {
        if (
            AppDomain
                .CurrentDomain.GetAssemblies()
                .SingleOrDefault(a => a.FullName == TestContext.Current.TestAssembly?.AssemblyName)
            is not { } assembly
        )
        {
            throw new InvalidOperationException("The test assembly could not be loaded.");
        }

        var seederTypes = assembly
            .GetTypes()
            .Where(t => t.IsAssignableTo(typeof(DbSeeder<TDataContext>)));

        foreach (var seeder in seederTypes.Select(SeederFactory))
        {
            await seeder.SeedAsync();
        }

        return;

        DbSeeder<TDataContext> SeederFactory(Type seederType)
        {
            return Activator.CreateInstance(seederType, dbContext) as DbSeeder<TDataContext>
                ?? throw new InvalidOperationException(
                    "The seeder type could not be constructed. "
                );
        }
    }
}
