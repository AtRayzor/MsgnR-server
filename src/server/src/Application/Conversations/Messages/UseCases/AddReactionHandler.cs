using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Conversations.DTOs;
using MessengeR.Server.Services.Conversations.Messages.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Conversations.Messages.UseCases;

public class AddOrUpdateReactionHandler(IMessageRepository repository)
    : IUseCaseCommandHandler<AddOrUpdateReactionDto,
        ReactionsCommandResponseDto>
{
    public async ValueTask<UseCaseResult<ReactionsCommandResponseDto>> Handle(
        AddOrUpdateReactionDto command,
        CancellationToken cancellationToken
    )
    {
        if (await repository.GetAsync(command.MessageId) is not { } message)
        {
            return UseCaseResult.Failure<ReactionsCommandResponseDto>(
                "The requested message was not found.",
                statusCode: 404
            );
        }

        message.AddReaction(command.Symbol, command.ReactorId);

        try
        {
            await repository.StoreAsync(message);

            return UseCaseResult.Success(new ReactionsCommandResponseDto());
        }
        catch (Exception exc)
        {
            return exc;
        }
    }
}