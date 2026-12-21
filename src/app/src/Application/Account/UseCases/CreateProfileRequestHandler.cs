using Mediator;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Account.DTOs;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.UseCases;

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
