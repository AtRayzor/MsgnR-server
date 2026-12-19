using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Conversations.DTOs;
using MessengeR.Server.Services.Conversations.Messages.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Conversations.Messages.UseCases;

public class DeleteReactionHandler(IMessageRepository repository)
    : IUseCaseCommandHandler<DeleteReactionDto, ReactionsCommandResponseDto>
{
    public async ValueTask<UseCaseResult<ReactionsCommandResponseDto>> Handle(
        DeleteReactionDto command,
        CancellationToken cancellationToken
    )
    {
        if (await repository.GetAsync(command.MessageId) is not { } message)
        {
            return UseCaseResult.Failure<ReactionsCommandResponseDto>(
                "The requested conversation was not found."
            );
        }
        
        
        try
        {
            message.RemoveReaction(command.ReactorId);
            await repository.StoreAsync(message);

            return UseCaseResult.Success(
                new ReactionsCommandResponseDto()
            );
        }
        catch (Exception)
        {
            return UseCaseResult.Failure<ReactionsCommandResponseDto>(
                "An unknown error occured.",
                statusCode: 500
            );
        }
    }
}
