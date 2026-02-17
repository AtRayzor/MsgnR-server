using AwesomeAssertions;
using Bogus;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Conversation.Specs;

namespace MessageR.Server.Domain.Tests.Conversations;

public class ConversationQuerySpecTests
{
    [Fact]
    public void QueryConversation()
    {
        var target = Data.RandomConversation();
        var id = ConversationId.Create(target.Id);
        var spec = new ConversationQuerySpecification(id);
        var readModel = Data
            .Conversations.AsQueryable()
            .Where(spec.Predicate)
            .Select(spec.Projection)
            .SingleOrDefault();
        var expected = new ConversationReadModel(
            ConversationId.Create(target.Id),
            GroupId.Create(target.GroupId),
            ConversationOwnerId.Create(target.OwnerAccountId),
            GroupName.CreateValueOrNull(target.GroupName),
            target.MemberAccounts.Select(ma => GroupMemberId.Create(ma.Id)),
            target.Messages.Count
        );

        readModel
            .Should()
            .Satisfy<ConversationReadModel>(rm => rm.Should().BeEquivalentTo(expected));
    }
}

file static class Data
{
    private static Faker Faker => field ??= new Faker { Random = new Randomizer(2324) };

    public static ICollection<Core.PersistenceModels.Conversation> Conversations
    {
        get
        {
            if (field is not null)
            {
                return field;
            }

            Randomizer.Seed = new Random(3434);

            var accountFaker = new Faker<Account>();
            var messageFaker = new Faker<Message>();
            messageFaker.RuleFor(e => e.Id, f => f.Random.Guid());
            messageFaker.RuleFor(e => e.Text, f => f.Lorem.Sentences(f.Random.Int(1, 5)));
            messageFaker.RuleFor(
                e => e.SentAt,
                f => DateTimeOffset.UtcNow + TimeSpan.FromSeconds(f.Random.Int(1, 7200))
            );

            accountFaker.RuleFor(e => e.Id, f => f.Random.Guid());
            accountFaker.RuleFor(e => e.DisplayName, f => f.Name.FirstName());
            Account[] accounts = [.. accountFaker.Generate(20)];

            var conversationFaker = new Faker<Core.PersistenceModels.Conversation>();
            conversationFaker.RuleFor(e => e.Id, f => f.Random.Guid());
            conversationFaker.RuleFor(e => e.GroupId, f => f.Random.Guid());
            conversationFaker.RuleFor(e => e.GroupName, f => f.Hacker.Noun());
            conversationFaker.RuleFor(
                e => e.CreatedAt,
                f => DateTimeOffset.UtcNow + TimeSpan.FromSeconds(f.Random.Int(1, 7200))
            );
            conversationFaker.RuleFor(
                e => e.MemberAccounts,
                f => f.Random.ArrayElements(accounts, f.Random.Int(2, 6))
            );
            conversationFaker.RuleFor(
                e => e.OwnerAccount,
                (f, e) => f.Random.CollectionItem(e.MemberAccounts)
            );
            conversationFaker.RuleFor(e => e.OwnerAccountId, (_, e) => e.OwnerAccount!.Id);
            conversationFaker.RuleFor(
                e => e.Messages,
                (ef, e) =>
                {
                    var clonedFaker = messageFaker.Clone();
                    clonedFaker.RuleFor(m => m.ConversationId, _ => e.Id);
                    clonedFaker.RuleFor(m => m.Conversation, _ => e);
                    clonedFaker.RuleFor(
                        m => m.SenderAccount,
                        f => f.Random.CollectionItem(e.MemberAccounts)
                    );
                    clonedFaker.RuleFor(m => m.SenderAccountId, (_, m) => m.SenderAccount!.Id);

                    return clonedFaker.Generate(ef.Random.Int(2, 30));
                }
            );

            field = conversationFaker.Generate(10);

            return field;
        }
    }

    public static Core.PersistenceModels.Conversation RandomConversation() =>
        Faker.Random.CollectionItem(Conversations);
}
