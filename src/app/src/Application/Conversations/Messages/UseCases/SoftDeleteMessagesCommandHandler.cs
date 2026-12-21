using Mediator;
using MsgnR.Server.Domain.Messages;
using MsgnR.Server.Services.Conversations.Messages.DTOs;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Conversations.Messages.UseCases;

public class SoftDeleteMessagesCommandHandler(IMessageRepository repository)
    : IUseCaseCommandHandler<SoftDeleteMessagesCommandDto>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        SoftDeleteMessagesCommandDto command,
        CancellationToken cancellationToken
    )
    {
        List<SoftDeleteMessagesSubCommandDto> subCommands = [.. command.SubCommands];

        try
        {
            var rootCommandPairs = (await repository.GetAllAsync(subCommands.Select(sub => sub.Id)))
                .Join(subCommands, root => root.Id, sub => sub.Id, (root, sub) => (root, sub))
                .ToList();

            foreach (var (root, (_, softDeletedAt)) in rootCommandPairs)
            {
                root.SoftDelete(softDeletedAt);
            }

            var messages = rootCommandPairs.Select(t => t.root);
            await repository.StoreAllAsync(messages);

            return UseCaseResult.Success();
        }
        catch (Exception exc)
        {
            return exc;
        }
    }
}
