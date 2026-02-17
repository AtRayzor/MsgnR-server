using Mediator;
using MessageR.Server.Domain.Conversation;
using MessengeR.Server.Services.Conversations.DTOs;
using MessengeR.Server.Services.Result;
using Microsoft.AspNetCore.Http;

namespace MessengeR.Server.Services.Conversations.UseCases;

internal sealed class CreateConversationCommandHandler(IConversationRepository repository)
    : ICommandHandler<CreateConversationCommandDto, UseCaseResult<CreateConversationResponseDto>>
{
    public async ValueTask<UseCaseResult<CreateConversationResponseDto>> Handle(
        CreateConversationCommandDto command,
        CancellationToken cancellationToken
    )
    {
        if (
            command is { GroupName: null, MemberIds: List<GroupMemberId> and [var mId0, var mId1] }
            && await repository.TryGetTwoPartyConversationAsync(mId0, mId1)
                is { } twoPartyConversation
        )
        {
            return UseCaseResult.Success(
                new CreateConversationResponseDto(
                    twoPartyConversation.Id,
                    twoPartyConversation.Group.Id
                )
            );
        }

        var conversation = ConversationRoot.New(
            command.OwnerAccountId,
            command.OwnerId,
            command.GroupName,
            command.MemberIds
        );

        try
        {
            await repository.StoreAsync(conversation);
        }
        catch (BadHttpRequestException e)
        {
            return UseCaseResult.Failure<CreateConversationResponseDto>(e.Message, e.StatusCode);
        }
        catch (Exception)
        {
            return UseCaseResult.Failure<CreateConversationResponseDto>(
                "The requested conversation was not created.",
                500
            );
        }

        return UseCaseResult.Success(
            new CreateConversationResponseDto(conversation.Id, conversation.Group.Id)
        );
    }
}
