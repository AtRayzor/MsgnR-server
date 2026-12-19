using Mediator;
using MessageR.Server.Core;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.UseCases;

public class CreateProfileRequestHandler(IUserAccountRepository repository)
    : IRequestHandler<CreateProfileCommandDto, UseCaseResult<CreateProfileResponseDto>>
{
    public async ValueTask<UseCaseResult<CreateProfileResponseDto>> Handle(
        CreateProfileCommandDto command,
        CancellationToken cancellationToken
    )
    {
        if (await repository.GetAsync(command.Id) is not { } account)
        {
            return UseCaseResult.Failure<CreateProfileResponseDto>(
                "The requested user account was not found.",
                statusCode: 404
            );
        }

        account.NewProfile(
            AccountUserId.Create(account.Credentials.Id.Value),
            command.ProfileId,
            account.Credentials.Email,
            command.Name,
            command.DisplayName,
            command.Birthdate,
            command.PhoneNumber
        );

        var profileId = account.Profile?.Id
            ?? throw new InvalidOperationException("The profile was not created.");
        await repository.StoreAsync(account);

        return UseCaseResult.Success(new CreateProfileResponseDto(profileId));
    }
}
