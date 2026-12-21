using Mediator;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.Messaging;

public static class SendEmailResultMappers
{
    extension(SendEmailResult sendEmailResult)
    {
        public UseCaseResult<Unit> ToUseCaseResult() =>
            sendEmailResult switch
            {
                SendEmailResult.SuccessResult => UseCaseResult.Success(),
                SendEmailResult.FailureResult(var errorMessage) => UseCaseResult.Failure(
                    errorMessage
                ),
            };
    }
}
