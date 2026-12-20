using MessageR.Server.Api.Models;
using MessageR.Server.Api.Models.Conversations;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.AddressBook;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Conversations.DTOs;
using MessengeR.Server.Services.Conversations.Messages.DTOs;
using CreateConversationCommand = MessageR.Server.Api.Models.Conversations.CreateConversationCommand;

namespace MessageR.Server.Api.Mappers;

public static class ConversationMappers
{
    extension(GroupMemberQueryResponseDto dto)
    {
        public GroupMemberQueryResponse ToResponse() =>
            new(
                Id: dto.Id.ToBase64(),
                ResourceId: dto.ResourceId.ToBase64(),
                AddressBookId: dto.AddressBookId.ToBase64(),
                DisplayName: dto.DisplayName.Value,
                GivenName: dto.Name.GivenName,
                FamilyName: dto.Name.FamilyName,
                FallbackColor: dto.FallbackColor.Value,
                Email: dto.Email.Value,
                PhoneNumber: dto.PhoneNumber?.FormatOrNull(),
                AvatarPhoto: dto.AvatarImage?.ToResponse()
            );
    }

    extension(IEnumerable<GroupMemberQueryResponseDto> dtos)
    {
        public IEnumerable<GroupMemberQueryResponse> ToResponses() =>
            dtos.Select(gm => gm.ToResponse());
    }

    extension(ConversationQuery query)
    {
        public ConversationQueryDto ToDto() =>
            new(ConversationId.FromBase64(query.Params.ConversationId));
    }

    extension(ConversationQueryResponseDto dto)
    {
        public ConversationQueryResponse ToResponse() =>
            new(
                Id: dto.Id.ToBase64(),
                GroupId: dto.GroupId.ToBase64(),
                OwnerId: dto.OwnerId.ToBase64(),
                GroupName: dto.GroupName.Value,
                GroupMemberIds: dto.MemberIds.ToBase64(),
                MessageCount: dto.MessageCount
            );
    }

    extension(IEnumerable<ConversationQueryResponseDto> dtos)
    {
        public IEnumerable<ConversationQueryResponse> ToResponses() =>
            dtos.Select(cr => cr.ToResponse());
    }

    extension(MessageQueryResponse)
    {
        public static MessageQueryResponse FromReadModel(ConversationMessageReadModel readModel) =>
            new(
                readModel.Id.ToBase64(),
                readModel.IdempotencyId.Value,
                readModel.ConversationId.ToBase64(),
                readModel.Text.Value,
                readModel.SenderId.ToBase64(),
                readModel.ParentId?.ToBase64(),
                readModel.CommentIds.Select(id => id.ToBase64()),
                readModel.SenderDisplayName.Value,
                readModel
                    .Reactions.Select(r => new MessageReactionQueryResponse(
                        r.ReactorId.ToBase64(),
                        r.Symbol.Value
                    ))
                    .ToArray(),
                readModel.Photos.Select(p => new ImageQueryResponse(
                    p.Id.ToBase64(),
                    p.Url.Value,
                    p.AltText.Value,
                    p.Description.Value
                )),
                readModel.SentAt.ToUnixTimeMilliseconds(),
                readModel.EditedAt?.ToUnixTimeMilliseconds()
            );

        public static MessageQueryResponse FromDto(MessagesQueryResponseDto dto) =>
            new(
                dto.Id.ToBase64(),
                dto.IdempotencyId.Value,
                dto.ConversationId.ToBase64(),
                dto.Text.Value,
                dto.SenderId.ToBase64(),
                dto.ParentId?.ToBase64(),
                dto.CommentIds.ToBase64(),
                dto.SenderDisplayName.Value,
                dto.Reactions.Select(r => new MessageReactionQueryResponse(
                    r.ReactorId.ToBase64(),
                    r.Symbol.Value
                )),
                dto.Photos.Select(p => new ImageQueryResponse(
                    p.Id.ToBase64(),
                    p.Url.Value,
                    p.AltText.Value,
                    p.Description.Value
                )),
                dto.SentAt.ToUnixTimeMilliseconds(),
                dto.EditedAt?.ToUnixTimeMilliseconds()
            );

        public static IEnumerable<MessageQueryResponse> FromReadModels(
            IEnumerable<ConversationMessageReadModel> readModels
        ) => readModels.Select(rm => MessageQueryResponse.FromReadModel(rm));

        public static IEnumerable<MessageQueryResponse> FromDtos(
            IEnumerable<MessagesQueryResponseDto> dtos
        ) => dtos.Select(MessageQueryResponse.FromDto);
    }

    extension(CreateConversationCommand model)
    {
        public CreateConversationCommandDto ToDto() =>
            new(
                AccountResourceId.FromBase64(model.ResourceId),
                ConversationId: ConversationId.FromBase64(model.Payload.ConversationId),
                GroupId: GroupId.FromBase64(model.Payload.GroupId),
                ConversationOwnerId.FromBase64(model.Payload.OwnerId),
                DateTimeOffset.FromUnixTimeMilliseconds(model.Payload.ResourceCreatedAt),
                GroupName.CreateValueOrNull(model.Payload.GroupName),
                model.Payload.InitialMemberIds.Select(mId => GroupMemberId.FromBase64(mId))
            );
    }

    extension(CreateConversationCommandResponse)
    {
        public static CreateConversationCommandResponse FromDto(
            CreateConversationResponseDto dto
        ) => new(dto.Id.ToBase64(), dto.GroupId.ToBase64());
    }

    extension(GroupMemberQueryResponse)
    {
        public static GroupMemberQueryResponse FromDto(GroupMemberQueryResponseDto dto) =>
            new(
                Id: dto.Id.ToBase64(),
                ResourceId: dto.ResourceId.ToBase64(),
                AddressBookId: dto.AddressBookId.ToBase64(),
                DisplayName: dto.DisplayName.Value,
                GivenName: dto.Name.GivenName,
                FamilyName: dto.Name.FamilyName,
                FallbackColor: dto.FallbackColor.Value,
                Email: dto.Email.Value,
                AvatarPhoto: dto.AvatarImage?.ToResponse(),
                PhoneNumber: dto.PhoneNumber?.FormatOrNull()
            );

        public static IEnumerable<GroupMemberQueryResponse> FromDtos(
            IEnumerable<GroupMemberQueryResponseDto> dtos
        ) => dtos.Select(GroupMemberQueryResponse.FromDto);
    }

    extension(SendMessageRequest request)
    {
        public SendMessageRequestDto ToDto() =>
            request.Params switch
            {
                SendMessageRequestParams.Edited edited => new SendEditedMessageRequestDto(
                    MessageId.FromBase64(edited.Id),
                    MessageText.CreateValue(request.Payload.Text),
                    DateTimeOffset.FromUnixTimeMilliseconds(edited.EditedAt),
                    DateTimeOffset.FromUnixTimeMilliseconds(edited.ResourceUpdatedAt)
                ),
                SendMessageRequestParams.New existingConversation => new SendNewMessageRequestDto(
                    MessageId.FromBase64(existingConversation.Id),
                    ConversationId.FromBase64(existingConversation.ConversationId),
                    IdempotencyId.CreateFromString(existingConversation.IdempotencyId),
                    MessageSenderId.FromBase64(request.AccountId),
                    CommentParentId.FromBase64OrNull(existingConversation.ParentId),
                    MessageText.CreateValue(request.Payload.Text),
                    DateTimeOffset.FromUnixTimeMilliseconds(existingConversation.SentAt),
                    DateTimeOffset.FromUnixTimeMilliseconds(existingConversation.ResourceCreatedAt)
                ),
            };
    }

    extension(MessageQuery query)
    {
        public MessageQueryDto ToDto() => new(MessageId.FromBase64(query.Params.Id));
    }

    extension(BulkSendMessagesRequest bulkSendMessagesRequest)
    {
        public (BulkSendMessagesRequestDto.New, BulkSendMessagesRequestDto.Edited) ToDtos()
        {
            var newMessages = bulkSendMessagesRequest.New.Select(
                MapNew(bulkSendMessagesRequest.AccountId)
            );
            var editedMessages = bulkSendMessagesRequest.Updated.Select(MapEdited);

            return (
                new BulkSendMessagesRequestDto.New(newMessages),
                new BulkSendMessagesRequestDto.Edited(editedMessages)
            );
        }

        static Func<
            BulkSendMessagesSubRequest<BulkSendMessageSubRequestParams.New>,
            BulkSendMessagesSubRequestDto.New
        > MapNew(string accountId) =>
            newRequest =>
                new(
                    MessageId.FromBase64(newRequest.Params.Id),
                    IdempotencyId.CreateFromString(newRequest.Params.IdempotencyId),
                    MessageSenderId.FromBase64(accountId),
                    ConversationId.FromBase64(newRequest.Params.ConversationId),
                    MessageText.CreateValue(newRequest.Payload.Text),
                    DateTimeOffset.FromUnixTimeMilliseconds(newRequest.Params.SentAt),
                    CommentParentId.FromBase64OrNull(newRequest.Params.ParentId),
                    DateTimeOffset.FromUnixTimeMilliseconds(newRequest.Params.ResourceCreatedAt)
                );

        static BulkSendMessagesSubRequestDto.Edited MapEdited(
            BulkSendMessagesSubRequest<BulkSendMessageSubRequestParams.Edited> editedRequest
        ) =>
            new(
                MessageId.FromBase64(editedRequest.Params.Id),
                MessageText.CreateValue(editedRequest.Payload.Text),
                DateTimeOffset.FromUnixTimeMilliseconds(editedRequest.Params.EditedAt),
                DateTimeOffset.FromUnixTimeMilliseconds(editedRequest.Params.EditedAt)
            );
    }

    extension(SoftDeleteMessagesCommand command)
    {
        public SoftDeleteMessagesCommandDto ToDto()
        {
            return new(command.SubCommands.Select(MapSubCommand));

            static SoftDeleteMessagesSubCommandDto MapSubCommand(
                SoftDeleteMessagesSubCommand subCommand
            ) =>
                new(
                    MessageId.FromBase64(subCommand.Params.Id),
                    DateTimeOffset.FromUnixTimeMilliseconds(subCommand.Params.SoftDeletedAt)
                );
        }
    }
}
