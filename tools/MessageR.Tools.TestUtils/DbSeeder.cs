using MessageR.Server.Infrastructure.Db;

namespace MessageR.Tools.TestUtils;

public interface IDbSeeder
{
    ValueTask SeedAsync();
}

public abstract class DbSeeder<TDataContext>(MessageRDbContext context, TDataContext dataContext)
    : IDbSeeder
{
    protected MessageRDbContext DbContext { get; } = context;
    protected TDataContext DataContext { get; } = dataContext;

    public abstract ValueTask SeedAsync();
}
