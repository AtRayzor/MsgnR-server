using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Design;

namespace MessageR.Server.Infrastructure.Db;

public class DesignTimeMessageRDbContextFactory : IDesignTimeDbContextFactory<MessageRDbContext>
{
    public MessageRDbContext CreateDbContext(string[] args)
    {
        var dbContextOptionsBuilder = new DbContextOptionsBuilder<MessageRDbContext>();
        dbContextOptionsBuilder.UseNpgsql();

        return new MessageRDbContext(dbContextOptionsBuilder.Options);
    }
}
