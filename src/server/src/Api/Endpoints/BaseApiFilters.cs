using MessageR.Server.Api.Auth;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Endpoints;

internal static class BaseApiFilters
{
    extension(IEndpointConventionBuilder conventionBuilder)
    {
        public IEndpointConventionBuilder AddClaimBindings()
        {
            conventionBuilder.AddEndpointFilter(ApplyUserClaims);

            return conventionBuilder;
        }
    }

    private static ValueTask<object?> ApplyUserClaims(
        EndpointFilterInvocationContext invocationContext,
        EndpointFilterDelegate next
    )
    {
        var contract =
            invocationContext
                .Arguments
                .OfType<IContractWithClaim>()
                .SingleOrDefault();
        

        var user = invocationContext.HttpContext.User;

        if (contract is IContractWithAccountId)
        {
            if (user.AccountId is not { } accountId)
            {
                return ValueTask.FromException<object?>(
                    new BadHttpRequestException(
                        "Unauthorized",
                        statusCode: 401
                    )
                );
            }

            BindClaimToContractModel(
                contract,
                nameof(IContractWithAccountId.AccountId),
                accountId
            );
        }
        
        if (contract is IContractWithUserId)
        {
            if (user.UserId is not { } userId)
            {
                return ValueTask.FromException<object?>(
                    new BadHttpRequestException(
                        "Unauthorized",
                        statusCode: 401
                    )
                );
            }

            BindClaimToContractModel(
                contract,
                nameof(IContractWithAccountId.AccountId),
                userId
            );
        }

        return next(invocationContext);
    }

    private static void BindClaimToContractModel(
        object contractModel,
        string propertyName,
        string valueToBind
    )
    {
        var type = contractModel.GetType();

        if (type.GetProperty(propertyName) is not { } propertyInfo)
        {
            return;
        }

        propertyInfo.SetValue(contractModel, valueToBind);
    }
}