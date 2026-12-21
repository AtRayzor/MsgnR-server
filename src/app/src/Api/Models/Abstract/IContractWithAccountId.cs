namespace MsgnR.Server.Api.Models.Abstract;

public interface IContractWithAccountId : IContractWithClaim
{
    string AccountId { get; }
}
