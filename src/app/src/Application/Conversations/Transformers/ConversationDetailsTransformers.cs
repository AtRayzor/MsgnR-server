using MsgnR.Server.Core.Ids;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Domain.Conversation.Operations;

namespace MsgnR.Server.Services.Conversations.Transformers;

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
