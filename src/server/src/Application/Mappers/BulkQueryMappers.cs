using MessageR.Server.Core;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Conversations.Mappers;

namespace MessengeR.Server.Services.Mappers;

public static class BulkQueryMappers
{
    extension<TId, TRead, TDto>(IEnumerable<TRead> readModels)
        where TRead : BulkQueryReadModel, IBulkQueryReadModel<TId>
        where TId : struct, ITypeSafeId<Guid>
        where TDto : notnull
    {
        public IEnumerable<TDto> ToDtos() => readModels.Select(MapToDto<TDto>);
    }

    private static TDto MapToDto<TDto>(BulkQueryReadModel readModel) =>
        readModel switch
        {
            ConversationDetailReadModel conversationDetailReadModel => (TDto)
                (object)conversationDetailReadModel.ToDto(),
            GroupMemberReadModel groupMemberReadModel => (TDto)(object)groupMemberReadModel.ToDto(),
            ConversationMessageReadModel conversationMessageReadModel => (TDto)
                (object)conversationMessageReadModel.ToDto(),
        };
}
