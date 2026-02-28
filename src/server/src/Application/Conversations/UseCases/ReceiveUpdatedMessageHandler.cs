using Mediator;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Conversation.Specs;
using MessengeR.Server.Services.Conversations.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Conversations.UseCases;

public class ReceiveUpdatedMessageHandler(
    IConversationRepository repository,
    IReadRepository<Message> readRepository
) : IRequestHandler<ReceivedUpdatedMessageDto, UseCaseResult<ReturnedMessageDto>>
{
    public async ValueTask<UseCaseResult<ReturnedMessageDto>> Handle(
        ReceivedUpdatedMessageDto request,
        CancellationToken cancellationToken
    )
    {
        if (await repository.GetAsync(request.ConversationId) is not { } conversation)
        {
            return UseCaseResult.Failure<ReturnedMessageDto>(
                "The requested conversation was not found.",
                statusCode: 404
            );
        }

        var newMessage = conversation.UpdateMessage(
            request.Id,
            request.SenderId,
            request.Text,
            request.SentAt,
            request.EditedAt
        );

        await repository.StoreAsync(conversation);

        if (
            await readRepository.ReadAsync(new MessageQuerySpec(newMessage.Id), cancellationToken)
            is not { } readModel
        )
        {
            return UseCaseResult.Failure<ReturnedMessageDto>(
                "Something went wrong.",
                statusCode: 500
            );
        }

        return UseCaseResult.Success(
            new ReturnedMessageDto(
                conversation.Id,
                conversation.Group.Id,
                newMessage.Id,
                newMessage.Text,
                newMessage.SentAt,
                newMessage.EditedAt,
                readModel.SenderDisplayName,
                readModel.SenderId
            )
        );
    }
}
