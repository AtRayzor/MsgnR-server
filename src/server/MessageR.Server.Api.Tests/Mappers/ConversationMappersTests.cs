using System;
using AwesomeAssertions;
using MessageR.Server.Api.Mappers.Accounts;
using MessageR.Server.Api.Models.Conversations;
using MessageR.Server.Core;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Conversation;
using Xunit;

namespace MessageR.Server.Api.Tests.Mappers;

public class ConversationMappersTests
{
    [Fact]
    public void MessagesQuery_FromReadModel()
    {
        var (readModel, expected) = DataFactory.MessagesQueryModels();

        var result = MessagesQueryEndpointResponseModel.FromReadModel(readModel);

        result.Should().Be(expected);
    }
}

file static class DataFactory
{
    private static Guid[] Guids =>
        field ??= [
            new Guid("3a8529aa-8639-4a4b-8588-3d9e21bc0c80"),
            new Guid("f334aae4-89e9-4c59-ba0b-28da586acbe0"),
            new Guid("4f1577d9-b077-4e99-bf73-c095f294c952"),
            new Guid(" 6d2bc6b2-f6b4-4e18-b23d-70c6bf78c6be"),
            new Guid("354fc5aa-b8fa-480f-9d89-d01fd3a77897"),
            new Guid("43ddd75f-7b62-408f-af57-c1fcb090b2c5"),
            new Guid("cb7ce483-0e2a-407b-8488-611e0299cc8d"),
            new Guid("251812f2-0c52-4db4-a297-7821f000ccb9"),
            new Guid("1b11e6b8-caec-402e-9ba5-cd45ea3d9f9d"),
            new Guid("960dfca7-4f7f-4935-989d-089f086ef8e6"),
            new Guid("220a1cc0-57c5-41d9-8f90-0c7ec999af14"),
            new Guid("ec9b9e43-cdc6-4566-95c6-46f3cb3945b7"),
            new Guid("484b7097-d75c-4e8f-adeb-b4ed065f7997"),
            new Guid("23f8bab4-779d-4bdb-b52e-5aab03841378"),
            new Guid("14f9f17f-3443-40d7-87c2-9e6fdaa198ee"),
            new Guid(" eb19b9ea-8052-47b9-85a1-816d80090939"),
            new Guid("b79e86de-98d2-4dd8-9ac6-02313cea7136"),
            new Guid("5160233f-bf9e-4758-9d2f-08fca257172d"),
            new Guid("4f45d788-b187-41fb-8cab-b609b6b67026"),
            new Guid("93e649e1-b6ed-4363-9aec-e077ba7ac5ac"),
        ];

    public static (
        ConversationMessageReadModel,
        MessagesQueryEndpointResponseModel
    ) MessagesQueryModels()
    {
        var messageId = Guids[0];
        const string text = "This is a test message.";
        var senderId = Guids[1];
        const string displayName = "Jack";
        const long sentAt = 1770964448;
        DateTimeOffset? editedAt = null;

        var readModel = new ConversationMessageReadModel(
            ConversationMessageId.Create(messageId),
            MessageText.CreateValue(text),
            MessageSenderId.Create(senderId),
            DisplayName.CreateValue(displayName),
            DateTimeOffset.FromUnixTimeMilliseconds(sentAt),
            editedAt
        );

        var endpointModel = new MessagesQueryEndpointResponseModel(
            messageId.ToBase64(),
            text,
            senderId.ToBase64(),
            displayName,
            sentAt,
            null
        );

        return (readModel, endpointModel);
    }
}
