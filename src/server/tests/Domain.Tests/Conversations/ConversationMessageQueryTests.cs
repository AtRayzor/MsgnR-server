using AwesomeAssertions;
using Bogus;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Conversation.Specs;
using Microsoft.EntityFrameworkCore;

namespace MessageR.Server.Domain.Tests.Conversations;

public class ConversationMessageQueryTests
{
    [Fact]
    public void QueryMessages()
    {
        var conversationId = Data.RandomConversationId();
        var targetMessages = Data.MessageByConversationId(conversationId);
        var spec = new ConversationMessageQuerySpecification(conversationId);
        var expected = targetMessages
            .OrderBy(m => m.EditedAt is null || m.SentAt >= m.EditedAt ? m.SentAt : m.EditedAt)
            .Select(m => new ConversationMessageReadModel(
                ConversationMessageId.Create(m.Id),
                MessageText.CreateValue(m.Text),
                MessageSenderId.Create(m.SenderAccountId),
                DisplayName.CreateValueOrNull(m.SenderAccount!.DisplayName),
                m.SentAt,
                m.EditedAt
            ))
            .ToArray();

        var messages = targetMessages
            .AsQueryable()
            .Where(spec.Predicate)
            .OrderBy(spec.OrderBy)
            .Select(spec.Projection)
            .ToArray();

        messages.Should().BeEquivalentTo(expected);
    }

    [Fact]
    public void PaginatedQueryMessage()
    {
        var conversationId = Data.RandomConversationId();
        var targetMessages = Data.MessageByConversationId(conversationId);
        var spec = new ConversationMessageQuerySpecification(conversationId, 2, 3);
        var expected = targetMessages
            .OrderBy(m => m.EditedAt is null || m.SentAt >= m.EditedAt ? m.SentAt : m.EditedAt)
            .Select(m => new ConversationMessageReadModel(
                ConversationMessageId.Create(m.Id),
                MessageText.CreateValue(m.Text),
                MessageSenderId.Create(m.SenderAccountId),
                DisplayName.CreateValueOrNull(m.SenderAccount!.DisplayName),
                m.SentAt,
                m.EditedAt
            ))
            .Skip(2)
            .Take(3)
            .ToArray();

        var messages = targetMessages
            .AsQueryable()
            .Where(spec.Predicate)
            .OrderBy(spec.OrderBy)
            .Skip(spec.Skip)
            .Take(spec.Take)
            .Select(spec.Projection)
            .ToArray();

        messages.Should().BeEquivalentTo(expected);
    }
}

file static class Data
{
    private static Faker Faker => field ??= new Faker { Random = new Randomizer(2324) };

    public static ICollection<Message> Messages
    {
        get
        {
            if (field is not null)
            {
                return field;
            }

            var accountFaker = new Faker<Account>();
            var conversationFaker = new Faker<Core.PersistenceModels.Conversation>();
            accountFaker.RuleFor(e => e.Id, f => f.Random.Guid());
            accountFaker.RuleFor(e => e.DisplayName, f => f.Name.FirstName());
            var accounts = accountFaker.Generate(20);
            conversationFaker.RuleFor(e => e.Id, f => f.Random.Guid());
            conversationFaker.RuleFor(
                e => e.MemberAccounts,
                f => f.Random.ArrayElements([.. accounts], f.Random.Int(2, 5))
            );
            var conversations = conversationFaker.Generate(10);

            Randomizer.Seed = new Random(63232);
            var messageFaker = new Faker<Message>();

            messageFaker.RuleFor(e => e.Id, f => f.Random.Guid());
            messageFaker.RuleFor(e => e.Text, f => f.Lorem.Sentences(f.Random.Int(1, 5)));
            messageFaker.RuleFor(
                e => e.SentAt,
                f => DateTimeOffset.UtcNow + TimeSpan.FromSeconds(f.Random.Int(1, 7200))
            );
            messageFaker.RuleFor(e => e.Conversation, f => f.Random.CollectionItem(conversations));
            messageFaker.RuleFor(e => e.ConversationId, (_, e) => e.Conversation!.Id);
            messageFaker.RuleFor(
                e => e.SenderAccount,
                (f, e) => f.Random.CollectionItem(e.Conversation!.MemberAccounts)
            );
            messageFaker.RuleFor(e => e.SenderAccountId, (_, e) => e.SenderAccount!.Id);

            field = messageFaker.Generate(250);

            return field;
        }
    }

    public static ConversationId RandomConversationId()
    {
        var message = Faker.Random.CollectionItem(Messages);

        return ConversationId.Create(message.ConversationId);
    }

    public static ICollection<Message> MessageByConversationId(ConversationId conversationId) =>
        Messages.Where(m => m.ConversationId == conversationId.Value).ToList();
}
