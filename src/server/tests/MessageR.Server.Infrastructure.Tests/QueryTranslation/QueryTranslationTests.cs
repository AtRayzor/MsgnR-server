using AwesomeAssertions;
using MessageR.Server.Core;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Conversation.Specs;
using MessageR.Server.Domain.UserConversations;
using MessageR.Server.Infrastructure.Db;
using MessageR.Server.Infrastructure.Specifications;
using Microsoft.EntityFrameworkCore;

namespace MessageR.Server.Infrastructure.Tests.QueryTranslation;

public class QueryTranslationTests
{
    [Fact]
    public void TranslatesConversationQuery()
    {
        const string expected = """
            -- @P_Value='2f95a8f7-e352-4a94-ae21-5d46c571e8e9'
            SELECT c."Id", c."GroupId", c."OwnerAccountId", c."GroupName" IS NOT NULL, c."GroupName", s."Id", s."ConversationsId", s."MemberAccountsId", (
                SELECT count(*)::int
                FROM "Messages" AS m
                WHERE c."Id" = m."ConversationId")
            FROM "Conversations" AS c
            LEFT JOIN (
                SELECT a0."Id", a."ConversationsId", a."MemberAccountsId"
                FROM "AccountConversation" AS a
                INNER JOIN "Accounts" AS a0 ON a."MemberAccountsId" = a0."Id"
            ) AS s ON c."Id" = s."ConversationsId"
            WHERE c."Id" = @P_Value
            ORDER BY c."Id", s."ConversationsId", s."MemberAccountsId"
            """;

        var id = ConversationId.Create(Guid.Parse("2f95a8f7-e352-4a94-ae21-5d46c571e8e9"));
        var spec = new ConversationQuerySpecification(id);
        var query = ContextProvider.DbContext.Conversations.ApplySpec(spec);
        var sql = query.ToQueryString();

        sql.Should().Be(expected);
    }

    [Fact]
    public void TranslatesMessageQuery()
    {
        const string expected = """
            -- @P_Value='2f95a8f7-e352-4a94-ae21-5d46c571e8e9'
            SELECT m."Id", m."Text", m."SenderAccountId", a."DisplayName", m."SentAt", m."EditedAt"
            FROM "Messages" AS m
            INNER JOIN "Conversations" AS c ON m."ConversationId" = c."Id"
            INNER JOIN "Accounts" AS a ON m."SenderAccountId" = a."Id"
            WHERE c."Id" = @P_Value
            ORDER BY CASE
                WHEN m."EditedAt" IS NULL THEN m."SentAt"
                ELSE m."EditedAt"
            END DESC
            """;

        var id = ConversationId.Create(Guid.Parse("2f95a8f7-e352-4a94-ae21-5d46c571e8e9"));
        var spec = new ConversationMessageQuerySpecification(id);
        var query = ContextProvider.DbContext.Messages.ApplySpec(spec);
        var sql = query.ToQueryString();

        sql.Should().Be(expected);
    }

    [Fact]
    public void TranslatesPaginatedMessageQuery()
    {
        const string expected = """
            -- @P_Value='2f95a8f7-e352-4a94-ae21-5d46c571e8e9'
            -- @p2='20'
            -- @p='10'
            SELECT s."Id", s."Text", s."SenderAccountId", a."DisplayName", s."SentAt", s."EditedAt"
            FROM (
                SELECT m."Id", m."EditedAt", m."SenderAccountId", m."SentAt", m."Text", CASE
                    WHEN m."EditedAt" IS NULL THEN m."SentAt"
                    ELSE m."EditedAt"
                END AS c
                FROM "Messages" AS m
                INNER JOIN "Conversations" AS c ON m."ConversationId" = c."Id"
                WHERE c."Id" = @P_Value
                ORDER BY CASE
                    WHEN m."EditedAt" IS NULL THEN m."SentAt"
                    ELSE m."EditedAt"
                END DESC
                LIMIT @p2 OFFSET @p
            ) AS s
            INNER JOIN "Accounts" AS a ON s."SenderAccountId" = a."Id"
            ORDER BY s.c DESC
            """;

        var id = ConversationId.Create(Guid.Parse("2f95a8f7-e352-4a94-ae21-5d46c571e8e9"));
        var spec = new ConversationMessageQuerySpecification(id, 10, 20);
        var query = ContextProvider.DbContext.Messages.ApplySpec(spec);
        var sql = query.ToQueryString();

        sql.Should().Be(expected);
    }

    [Fact]
    public void TranslateUserConversationQuery()
    {
        const string expected = """
            -- @accountId_Value='2f95a8f7-e352-4a94-ae21-5d46c571e8e9'
            SELECT c."Id", c."GroupId", c."GroupName", m0."Id", m0."Text", m0."SentAt", m0."EditedAt"
            FROM "Conversations" AS c
            LEFT JOIN "Messages" AS m0 ON c."Id" = m0."ConversationId"
            WHERE EXISTS (
                SELECT 1
                FROM "AccountConversation" AS a
                INNER JOIN "Accounts" AS a0 ON a."MemberAccountsId" = a0."Id"
                WHERE c."Id" = a."ConversationsId" AND a0."Id" = @accountId_Value)
            ORDER BY (
                SELECT m."SentAt"
                FROM "Messages" AS m
                WHERE c."Id" = m."ConversationId"
                ORDER BY COALESCE(m."EditedAt", m."SentAt") DESC
                LIMIT 1), c."Id"
            """;

        var id = UserConversationAccountId.Create(
            Guid.Parse("2f95a8f7-e352-4a94-ae21-5d46c571e8e9")
        );
        var spec = UserConversationsQuerySpec.Create(id);
        var query = ContextProvider.DbContext.Conversations.ApplySpec(spec);
        var sql = query.ToQueryString();

        sql.Should().Be(expected);
    }
}

file static class ContextProvider
{
    public static MessageRDbContext DbContext => field ??= CreateDbContext();

    private static MessageRDbContext CreateDbContext()
    {
        var dbContextOptionsBuilder = new DbContextOptionsBuilder<MessageRDbContext>();
        dbContextOptionsBuilder.UseNpgsql();

        return new MessageRDbContext(dbContextOptionsBuilder.Options);
    }
}
