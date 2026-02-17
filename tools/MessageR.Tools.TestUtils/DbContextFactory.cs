using MessageR.Server.Infrastructure.Db;
using Microsoft.EntityFrameworkCore;

namespace MessageR.Tools.TestUtils;

public static class DbContextFactory
{
    public static MessageRDbContext CreateContext(string connectionString)
    {
        var builder = new DbContextOptionsBuilder<MessageRDbContext>();
        builder.UseNpgsql(connectionString);

        return new MessageRDbContext(builder.Options);
    }
}
