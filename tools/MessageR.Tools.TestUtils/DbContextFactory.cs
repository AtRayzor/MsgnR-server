using Microsoft.EntityFrameworkCore;
using MsgnR.Server.Infrastructure.Db;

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
