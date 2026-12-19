namespace MessageR.Server.Api.Models.Abstract;

public interface IContractWithAccountId: IContractWithClaim
{
    string AccountId { get;  }
}