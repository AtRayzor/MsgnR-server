using Mediator;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Account.DTOs;
using MsgnR.Server.Services.Media;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.UseCases;

public class SetProfileAvatarRequestHandler(
    IUserAccountRepository accountRepository,
    IImageService imageService
) : IRequestHandler<SetProfileAvatarRequestDto, UseCaseResult<Unit>>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        SetProfileAvatarRequestDto request,
        CancellationToken cancellationToken
    )
    {
        if (await accountRepository.GetAsync(request.AccountId) is not { } account)
        {
            return UseCaseResult.Failure<Unit>(
                new ErrorResponse("The requested account was not found.", StatusCode: 404)
            );
        }
        var key = $"avatar/{account.ResourceId.ToBase64()}";

        try
        {
            if (
                await imageService.PutImage(
                    key,
                    request.Image.Data.Value,
                    request.Image.FileHandle.GetMimeType().Value
                )
                is not { } url
            )
            {
                return UseCaseResult.Failure<Unit>("The image was not saved.", statusCode: 500);
            }

            account.SetProfilePhoto(
                request.Image.FileHandle,
                MediaUrl.CreateValueOrNull(url),
                request.Image.AltText,
                request.Image.Description
            );
            await accountRepository.StoreAsync(account);

            return UseCaseResult.Success(Unit.Value);
        }
        catch (Exception)
        {
            return UseCaseResult.Failure<Unit>("The image was not saved.", statusCode: 500);
        }
    }
}
