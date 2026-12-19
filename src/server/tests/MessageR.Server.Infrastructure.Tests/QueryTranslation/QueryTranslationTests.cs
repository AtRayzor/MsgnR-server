using AwesomeAssertions;
using MessageR.Server.Core;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Conversation.Specs;
using MessageR.Server.Domain.Messages.Specs;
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
            SELECT c."Id", c."GroupId", c."OwnerAccountId", c."GroupName" IS NOT NULL, c."GroupName", s."Id", s."AccountResourceId", s."ConversationId", (
                SELECT count(*)::int
                FROM "Messages" AS m
                WHERE c."Id" = m."ConversationId")
            FROM "Conversations" AS c
            LEFT JOIN (
                SELECT a0."Id", a."AccountResourceId", a."ConversationId"
                FROM "AccountConversations" AS a
                INNER JOIN "Accounts" AS a0 ON a."AccountResourceId" = a0."PublicId"
            ) AS s ON c."Id" = s."ConversationId"
            WHERE c."Id" = @P_Value
            ORDER BY c."Id", s."AccountResourceId", s."ConversationId"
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
            ORDER BY m."SentAt"
            """;

        var id = ConversationId.Create(Guid.Parse("2f95a8f7-e352-4a94-ae21-5d46c571e8e9"));
        var spec = MessageQuerySpec.Create(id);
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
                SELECT m."Id", m."EditedAt", m."SenderAccountId", m."SentAt", m."Text"
                FROM "Messages" AS m
                INNER JOIN "Conversations" AS c ON m."ConversationId" = c."Id"
                WHERE c."Id" = @P_Value
                ORDER BY m."SentAt"
                LIMIT @p2 OFFSET @p
            ) AS s
            INNER JOIN "Accounts" AS a ON s."SenderAccountId" = a."Id"
            ORDER BY s."SentAt"
            """;

        var id = ConversationId.Create(Guid.Parse("2f95a8f7-e352-4a94-ae21-5d46c571e8e9"));
        var spec = MessageQuerySpec.Create(id, after: DateTimeOffset.MinValue);
        var query = ContextProvider.DbContext.Messages.ApplySpec(spec);
        var sql = query.ToQueryString();

        sql.Should().Be(expected);
    }

    [Fact]
    public void TranslateUserConversationQuery()
    {
        const string expected = """
            -- @accountId_Value='2f95a8f7-e352-4a94-ae21-5d46c571e8e9'
            SELECT s."Id", s."GroupId", s."GroupName", a."Id", s."AccountResourceId", s."ConversationId", s0."Id", s0."Text", s0."PublicId", s0."DisplayName", s0."SentAt", s0."EditedAt", s0."Id0"
            FROM "Accounts" AS a
            INNER JOIN (
                SELECT c."Id", c."GroupId", c."GroupName", a0."AccountResourceId", a0."ConversationId"
                FROM "AccountConversations" AS a0
                INNER JOIN "Conversations" AS c ON a0."ConversationId" = c."Id"
            ) AS s ON a."PublicId" = s."AccountResourceId"
            LEFT JOIN (
                SELECT m."Id", m."Text", a1."PublicId", a1."DisplayName", m."SentAt", m."EditedAt", a1."Id" AS "Id0", m."ConversationId"
                FROM "Messages" AS m
                INNER JOIN "Accounts" AS a1 ON m."SenderAccountId" = a1."Id"
            ) AS s0 ON s."Id" = s0."ConversationId"
            WHERE a."Id" = @accountId_Value
            ORDER BY a."Id", s."AccountResourceId", s."ConversationId", s."Id", s0."SentAt", s0."Id"
            """;

        var id = UserConversationAccountId.Create(
            Guid.Parse("2f95a8f7-e352-4a94-ae21-5d46c571e8e9")
        );
        var spec = UserConversationsQuerySpec.Create(id);
        var query = ContextProvider.DbContext.Accounts.ApplySpec(spec);
        var sql = query.ToQueryString();

        sql.Should().Be(expected);
    }

    [Fact]
    public void TranslateUserContactsQuery()
    {
        const string expected = """

            """;

        var id = UserAccountId.Create(Guid.Parse("2f95a8f7-e352-4a94-ae21-5d46c571e8e9"));

        var spec = UserContactsQuerySpec.Create(id);
        var query = ContextProvider.DbContext.Accounts.ApplySpec(spec);
        var sql = query.ToQueryString();

        sql.Should().Be(expected);
    }

    [Fact]
    public void TranslateUserContactsQuerySpec()
    {
        const string expected = """
            -- @accountId_Value='2f95a8f7-e352-4a94-ae21-5d46c571e8e9'
            SELECT a."PublicId", a."DisplayName", u."Email", i."Id" IS NOT NULL, a."Id", i."FileName", i."Extension", i."Url", i."AltText", i."Description"
            FROM "Accounts" AS a
            INNER JOIN "Users" AS u ON a."UserId" = u."Id"
            LEFT JOIN "Images" AS i ON a."Id" = i."AccountId"
            WHERE a."Id" <> @accountId_Value AND u."EmailConfirmed" AND NOT (u."EmailModified") AND a."ActivatedAt" IS NOT NULL AND a."SuspendedAt" IS NULL AND EXISTS (
                SELECT 1
                FROM "AccountRelationships" AS a0
                INNER JOIN "Accounts" AS a1 ON a0."AccountId" = a1."Id"
                WHERE a."Id" = a0."TargetAccountId" AND a1."Id" = @accountId_Value)
            """;

        var id = UserAccountId.Create(Guid.Parse("2f95a8f7-e352-4a94-ae21-5d46c571e8e9"));
        var spec = UserContactsQuerySpec.Create(id);
        var query = ContextProvider.DbContext.Accounts.ApplySpec(spec);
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
