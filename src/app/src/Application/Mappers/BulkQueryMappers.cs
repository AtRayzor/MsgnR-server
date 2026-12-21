using MsgnR.Server.Core.Ids;
using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Domain.Messages;
using MsgnR.Server.Services.Conversations.Mappers;

namespace MsgnR.Server.Services.Mappers;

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
