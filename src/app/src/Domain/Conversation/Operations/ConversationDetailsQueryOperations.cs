using MessageR.Server.Core;
using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Conversation.Operations;

[Obsolete("Functionality is handled by the client app.")]
public static class ConversationDetailsQueryOperations
{
    extension(ConversationDetailReadModel readModel)
    {
        public GroupName GetGroupName(GroupMemberId memberId)
        {
            if (readModel is not { MemberIds.Length: 2, GroupName.IsEmpty: true })
            {
                return readModel.GroupName;
            }

            var otherMember = readModel.MemberIds.FirstOrDefault(m => m != memberId)
                is { IsEmpty: false } other
                ? other
                : throw new InvalidOperationException(
                    "The group should have one or more members other than the current user."
                );

            return default;
        }
    }
}
