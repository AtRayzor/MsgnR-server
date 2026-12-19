using Bogus;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Utils;
using MessageR.Server.Infrastructure.Db;
using MessageR.Tools.TestUtils;
using Microsoft.EntityFrameworkCore;

namespace MessageR.Server.IntegrationTests.Utils;

/*[DataContext]
public sealed class ConversationDataContext
{
    public List<Conversation> Conversations
    {
        get => field ??= [];
        set;
    }
}

public class ConversationSeeder(
    MessageRDbContext context,
    ConversationDataContext dataContext,
    AccountDataContext accountDataContext
) : DbSeeder<ConversationDataContext>(context, dataContext)
{
    private const int Seed = 2340;

    public override async ValueTask SeedAsync()
    {
        Randomizer.Seed = new Random(Seed);

        if (
            accountDataContext
            is not { Accounts: { Count: > 0 } accounts, TestUsers: { Count: > 0 } testUsers }
        )
        {
            throw new InvalidOperationException(
                "The accounts data context has not yet been initialized."
            );
        }

        var messageFaker = new Faker<Message>();
        var conversationFaker = new Faker<Conversation>();

        conversationFaker.CustomInstantiator(faker =>
        {
            var memberAccounts = faker.Random.ArrayElements([.. accounts], faker.Random.Int(2, 5));
            var ownerAccount = faker.Random.CollectionItem(memberAccounts);
            var groupName = memberAccounts.Length > 2 ? faker.Hacker.Noun() : null;

            return new Conversation
            {
                Id = faker.Random.Guid(),
                GroupId = faker.Random.Guid(),
                GroupName = groupName,
                MemberAccounts = memberAccounts,
                OwnerAccountId = ownerAccount.PublicId,
            };
        });

        var conversations = conversationFaker.Generate(100);
        var conversationsToInsert = conversations.Take(99).ToList();

        messageFaker.CustomInstantiator(faker =>
        {
            var relatedConversation = faker.Random.CollectionItem(conversationsToInsert);
            var senderAccount = faker.Random.CollectionItem(relatedConversation.MemberAccounts);
            DateTimeOffset? editedAt =
                faker.Random.Int(0, 9) == 9
                    ? faker.Date.RecentOffset(faker.Random.Int(1, 5)).ToUniversalTime()
                    : null;

            return new Message
            {
                Id = faker.Random.Guid(),
                IdempotencyId = faker.Random.Guid().ToBase64(),
                ConversationId = relatedConversation.Id,
                SenderAccountId = senderAccount.Id,
                Text = faker.Lorem.Sentences(faker.Random.Int(1, 8)),
                SentAt = faker.Date.RecentOffset(faker.Random.Int(1, 5)).ToUniversalTime(),
                EditedAt = editedAt,
            };
        });

        var messages = messageFaker.Generate(500);
        var accountConversations = conversationsToInsert
            .SelectMany(c =>
                c.MemberAccounts.Select(a => new AccountConversation
                {
                    AccountResourceId = a.PublicId,
                    ConversationId = c.Id,
                })
            )
            .ToList();

        foreach (var conversation in conversationsToInsert)
        {
            conversation.MemberAccounts = [];
        }

        await DbContext.Conversations.AddRangeAsync(conversationsToInsert);
        await DbContext.Messages.AddRangeAsync(messages);
        await DbContext.SaveChangesAsync();
        await DbContext.AccountConversations.AddRangeAsync(accountConversations);
        await DbContext.SaveChangesAsync();

        DataContext.Conversations = conversations;
    }
}*/
