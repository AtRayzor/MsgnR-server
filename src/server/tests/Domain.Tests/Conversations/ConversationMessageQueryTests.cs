using AwesomeAssertions;
using Bogus;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Utils;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Messages;
using MessageR.Server.Domain.Messages.Specs;

namespace MessageR.Server.Domain.Tests.Conversations;

public class ConversationMessageQueryTests
{
    [Fact]
    public void QueryMessagesById()
    {
        var data = new Data(3014);
        Message[] entities = [.. data.MessageFaker.Generate(10)];
        var expectedMessage = data.Faker.Random.ArrayElement(entities);
        var id = MessageId.Create(expectedMessage.Id);
        var spec = MessageQuerySpec.Create(id);
        var queryable = entities.AsQueryable();

        var messages =
            queryable
                .Where(spec.Predicate)
                .Select(spec.Projection)
                .ToArray();

        messages.Should().HaveCount(1);
        messages[0].Id.Should().Be(id);
    }

    [Fact]
    public void QueryMessagesAfterTime()
    {
        var data = new Data(10293);
        var afterBaseTimeWithTargetEntities =
            data.MessageFaker.Generate(
                5,
                $"{Data.HasTargetAccountRuleSet},{Data.AfterBaseTimeRuleSet}"
            );
        var afterBaseTimeWithoutTargetEntities = data.MessageFaker.Generate(
            5,
            $"{Data.DoesNotHaveTargetAccountRuleSet},{Data.AfterBaseTimeRuleSet}"
        );
        var beforeBaseTimeEntities =
            data.MessageFaker.Generate(10, Data.BeforeBaseTimeRuleSet);
        var account = data.TargetAccount!;
        var accountId = UserAccountId.Create(account.Id);

        MessageId[] ids =
        [
            .. afterBaseTimeWithTargetEntities.Select(e =>
                MessageId.Create(e.Id)
            ),
        ];
        var spec = MessageQuerySpec.Create(accountId, data.BaseOffset);
        var queryable = afterBaseTimeWithTargetEntities
            .Concat(afterBaseTimeWithoutTargetEntities)
            .Concat(beforeBaseTimeEntities)
            .Shuffle()
            .AsQueryable();

        var messages =
            queryable
                .Where(spec.Predicate)
                .Select(spec.Projection)
                .ToArray();

        messages.Should().HaveCount(5);
        messages.Select(m => m.Id).Should().OnlyContain(mId => ids.Contains(mId));
    }
}

file sealed class Data(int seed)
{
    public const string DoesNotHaveTargetAccountRuleSet = "nonTargetAccount";
    public const string HasTargetAccountRuleSet = "targetAccount";
    public const string BeforeBaseTimeRuleSet = "beforeBaseTime";
    public const string AfterBaseTimeRuleSet = "afterBaseTime";

    public Faker Faker => field ??=
        new Faker().Also(f => f.Random = new Randomizer(seed + 450));

    public Faker<Message> MessageFaker => field ??= BuildFaker();

    public Account? TargetAccount { get; private set; }

    public DateTimeOffset BaseOffset { get; } = new(
        2026,
        10,
        25,
        12,
        52,
        0,
        TimeSpan.Zero
    );

    public string[] IdempotencyIds => field ??=
    [
        "TylYavRCukiCFtPtK9ebwQ",
        "wjcDGvIOqEuulxQZ5FZyIA",
        "ATMvYl90Ik6qW1jaIqKAfQ",
        "XJAVNH3Ql0CfXobGgX11_g",
        "fOidrGOEDE-OiYpA8FUdMw",
        "I5cviMiXsUChWZmSnCHreQ",
        "k7S8y2dTI0Wq3HmC4699jg",
        "E8kqfG9eAECUyr6IQa91vg",
        "kIrSulTpxEKY5DuIc4BnLg",
        "Mr26cJbPuECAbfiK7zkBUA"
    ];

    private Faker<Message> BuildFaker()
    {
        var accountFaker = new Faker<Account>();
        var conversationFaker =
            new Faker<Core.PersistenceModels.Conversation>();
        var messageFaker = new Faker<Message>();
        accountFaker.UseSeed(seed);
        conversationFaker.UseSeed(seed + 100);
        messageFaker.UseSeed(seed + 200);

        accountFaker.CustomInstantiator(AccountInitiator);
        Account[] accounts = [.. accountFaker.Generate(10)];
        conversationFaker.CustomInstantiator(
            ConversationInitiatorFactory(accounts)
        );
        Core.PersistenceModels.Conversation[] conversations =
            [.. conversationFaker.Generate(20)];
        messageFaker.CustomInstantiator(
            MessageInitiatorFactory(conversations, BaseOffset)
        );

        messageFaker.RuleSet(
            AfterBaseTimeRuleSet,
            rs =>
            {
                rs.Rules((faker, message) =>
                    {
                        faker.DateTimeReference = BaseOffset.DateTime;
                        var dist = faker.Random.Double();
                        message.CreatedAt = faker.Date.FutureOffset();
                        var offset = faker.Date.FutureOffset();

                        switch (dist)
                        {
                            case < 0.1:
                            {
                                message.ResourceDeletedAt = offset;
                                message.ResourceCreatedAt =
                                    faker.Date.PastOffset(refDate: offset);
                            }
                                break;
                            case <= 0.1 and < 0.35:
                            {
                                message.ResourceUpdatedAt = offset;
                                message.ResourceCreatedAt =
                                    faker.Date.PastOffset(refDate: offset);
                            }
                                break;
                            default:
                                message.ResourceCreatedAt = offset;
                                break;
                        }
                    }
                );
            }
        );

        messageFaker.RuleSet(
            BeforeBaseTimeRuleSet,
            rs =>
            {
                rs.Rules((faker, message) =>
                    {
                        faker.DateTimeReference = BaseOffset.DateTime;
                        var dist = faker.Random.Double();
                        message.CreatedAt = faker.Date.FutureOffset();
                        var offset = faker.Date.PastOffset();

                        switch (dist)
                        {
                            case < 0.1:
                            {
                                message.ResourceDeletedAt = offset;
                                message.ResourceCreatedAt =
                                    faker.Date.PastOffset(refDate: offset);
                            }
                                break;
                            case <= 0.1 and < 0.35:
                            {
                                message.ResourceUpdatedAt = offset;
                                message.ResourceCreatedAt =
                                    faker.Date.PastOffset(refDate: offset);
                            }
                                break;
                            default:
                                message.ResourceCreatedAt = offset;
                                break;
                        }
                    }
                );
            }
        );

        var targetAccount = Faker.Random.ArrayElement(accounts);

        messageFaker.RuleSet(
            HasTargetAccountRuleSet,
            rs =>
            {
                rs.Rules((faker, message) =>
                    {
                        while (message.Conversation?.MemberAccounts.All(a =>
                                   a.Id != targetAccount.Id
                               ) is true)
                        {
                            var conversation =
                                faker.Random.ArrayElement(conversations);
                            message.Conversation = conversation;
                            message.ConversationId = conversation.Id;
                        }
                    }
                );
            }
        );


        messageFaker.RuleSet(
            DoesNotHaveTargetAccountRuleSet,
            rs =>
            {
                rs.Rules((faker, message) =>
                    {
                        while (message.Conversation?.MemberAccounts.Any(a =>
                                   a.Id == targetAccount.Id
                               ) is true)
                        {
                            var conversation =
                                faker.Random.ArrayElement(conversations);
                            message.Conversation = conversation;
                            message.ConversationId = conversation.Id;
                        }
                    }
                );
            }
        );

        TargetAccount = targetAccount;

        return messageFaker;
    }

    private static Func<Faker, Message> MessageInitiatorFactory(
        Core.PersistenceModels.Conversation[] conversations,
        DateTimeOffset baseTime
    )
    {
        return Initiator;

        Message Initiator(Faker faker)
        {
            var containingConversation =
                faker.Random.ArrayElement(conversations);
            var senderAccount = faker.Random.ArrayElement(
                [.. containingConversation.MemberAccounts]
            );
            var twentyDays = TimeSpan.FromDays(20);
            var thirtyDays = TimeSpan.FromDays(30);

            faker.DateTimeReference = baseTime.DateTime;
            var offset = faker.Date.Timespan(thirtyDays);
            var resourceCreatedAt =
                faker.Random.Bool() ? baseTime + offset : baseTime - offset;
            DateTimeOffset? resourceUpdatedAt = faker.Random.Double() < 0.55
                ? resourceCreatedAt + faker.Date.Timespan(twentyDays)
                : null;
            DateTimeOffset? resourceDeletedAt = faker.Random.Double() < 0.1
                ? resourceCreatedAt + faker.Date.Timespan(twentyDays)
                : null;

            return new Message
            {
                Id = faker.Random.Guid(),
                IdempotencyId = faker.Random.Guid().ToBase64(),
                SenderAccountId = senderAccount.Id,
                SenderAccount = senderAccount,
                ConversationId = containingConversation.Id,
                Conversation = containingConversation,
            };
        }
    }

    private static Func<Faker, Core.PersistenceModels.Conversation>
        ConversationInitiatorFactory(Account[] accounts)
    {
        return Initiator;

        Core.PersistenceModels.Conversation Initiator(Faker faker)
        {
            var memberCount = faker.Random.Int(2, 8);
            var memberAccounts =
                faker.Random.ArrayElements(accounts, memberCount);
            var account = faker.Random.ArrayElement(memberAccounts);

            return new Core.PersistenceModels.Conversation
            {
                Id = faker.Random.Guid(),
                OwnerAccountId = account.Id,
                OwnerAccount = account,
                MemberAccounts = memberAccounts,
                GroupId = faker.Random.Guid(),
            };
        }
    }

    private static Account AccountInitiator(Faker faker)
    {
        return new Account
        {
            Id = faker.Random.Guid(),
            UserId = faker.Random.Guid(),
            PublicId = faker.Random.Guid(),
        };
    }
}