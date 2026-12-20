using MessageR.Server.Core;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Conversation.Operations;

namespace MessengeR.Server.Services.Conversations.Transformers;

[Obsolete("Functionality is handled by the client app.")]
internal static class ConversationDetailsTransformers
{
    extension(ConversationDetailReadModel readModel)
    {
        public ConversationDetailReadModel InsureGroupName(AccountResourceId resourceId)
        {
            var memberId = GroupMemberId.Create(resourceId.Value);
            var groupName = readModel.GetGroupName(memberId);

            return groupName == readModel.GroupName
                ? readModel
                : readModel with
                {
                    GroupName = groupName,
                };
        }
    }

    extension(IEnumerable<ConversationDetailReadModel> readModels)
    {
        public IEnumerable<ConversationDetailReadModel> InsureGroupNames(
            AccountResourceId resourceId
        ) => readModels.Select(rm => rm.InsureGroupName(resourceId));
    }
}
