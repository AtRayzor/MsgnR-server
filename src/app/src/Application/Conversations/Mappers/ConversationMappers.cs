using MessageR.Server.Domain.Conversation;
using MessengeR.Server.Services.Conversations.DTOs;
using MessengeR.Server.Services.Media.Mappers;

namespace MessengeR.Server.Services.Conversations.Mappers;

public static class ConversationDetailsMappers
{
    extension(ConversationDetailReadModel readModel)
    {
        public ConversationQueryResponseDto ToDto() =>
            new(
                Id: readModel.Id,
                OwnerId: readModel.OwnerId,
                GroupId: readModel.GroupId,
                GroupName: readModel.GroupName,
                MemberIds: [.. readModel.MemberIds],
                MessageCount: readModel.MessageIds.Length
            );
    }

    extension(IEnumerable<ConversationDetailReadModel> readModels)
    {
        public IEnumerable<ConversationQueryResponseDto> ToDtos() =>
            readModels.Select(rm => rm.ToDto());
    }

    extension(GroupMemberReadModel readModel)
    {
        public GroupMemberQueryResponseDto ToDto() =>
            new(
                Id: readModel.Id,
                ResourceId: readModel.ResourceId,
                AddressBookId: readModel.AddressBookId,
                Name: readModel.Name,
                DisplayName: readModel.DisplayName,
                FallbackColor: readModel.FallbackColor,
                Email: readModel.Email,
                AvatarImage: readModel.AvatarPhoto?.ToDto(),
                PhoneNumber: readModel.PhoneNumber
            );
    }

    extension(IEnumerable<GroupMemberReadModel> readModels)
    {
        public IEnumerable<GroupMemberQueryResponseDto> ToDtos() =>
            readModels.Select(rm => rm.ToDto());
    }
}
