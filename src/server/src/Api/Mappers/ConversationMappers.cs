using MessageR.Server.Api.Models.Conversations;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.UserConversations;
using MessengeR.Server.Services.Conversations.DTOs;

namespace MessageR.Server.Api.Mappers.Accounts;

public static class ConversationMappers
{
    extension(ConversationQueryEndpointResponseModel)
    {
        public static ConversationQueryEndpointResponseModel FromReadModel(
            ConversationReadModel readModel
        ) =>
            new(
                readModel.Id.ToBase64(),
                readModel.GroupId.ToBase64(),
                readModel.OwnerId.ToBase64(),
                readModel.GroupName?.Value,
                [.. readModel.GroupMemberIds.Select(id => id.ToBase64())],
                readModel.MessageCount
            );
    }

    extension(MessagesQueryEndpointResponseModel)
    {
        public static MessagesQueryEndpointResponseModel FromReadModel(
            ConversationMessageReadModel readModel
        ) =>
            new(
                readModel.Id.ToBase64(),
                readModel.Text.Value,
                readModel.SenderId.ToBase64(),
                readModel.SenderDisplayName.Value,
                readModel.SentAt.ToUnixTimeMilliseconds(),
                readModel.EditedAt?.ToUnixTimeMilliseconds()
            );

        public static IEnumerable<MessagesQueryEndpointResponseModel> FromReadModels(
            IEnumerable<ConversationMessageReadModel> readModels
        ) => readModels.Select(rm => MessagesQueryEndpointResponseModel.FromReadModel(rm));
    }

    extension(UserConversationsEndpointResponseModel)
    {
        public static UserConversationsEndpointResponseModel FromReadModel(
            UserConversationReadModel readModel
        ) =>
            new(
                readModel.Id.ToBase64(),
                readModel.GroupId.ToBase64(),
                readModel.GroupName?.Value,
                readModel.LatestMessageCollection is [.., var latest]
                    ? new UserConversationsEndpointResponseModel.LatestMessageModel(
                        latest.Id.ToBase64(),
                        latest.Text.Value,
                        latest.SenderId.ToBase64(),
                        latest.SenderName.Value,
                        latest.SentAt.ToUnixTimeMilliseconds(),
                        latest.EditedAt?.ToUnixTimeMilliseconds()
                    )
                    : null
            );

        public static IEnumerable<UserConversationsEndpointResponseModel> FromReadModels(
            IEnumerable<UserConversationReadModel> readModels
        ) => readModels.Select(rm => UserConversationsEndpointResponseModel.FromReadModel(rm));
    }

    extension(CreateConversationEndpointRequestModel model)
    {
        public CreateConversationCommandDto ToDto() =>
            new(
                UserAccountId.FromBase64(model.AccountId),
                ConversationOwnerId.FromBase64(model.Body.OwnerId),
                GroupName.CreateValueOrNull(model.Body.GroupName),
                model.Body.InitialMemberIds.Select(mId => GroupMemberId.FromBase64(mId))
            );
    }

    extension(CreateConversationEndpointResponseModel)
    {
        public static CreateConversationEndpointResponseModel FromDto(
            CreateConversationResponseDto dto
        ) => new(dto.Id.ToBase64(), dto.GroupId.ToBase64());
    }
}
