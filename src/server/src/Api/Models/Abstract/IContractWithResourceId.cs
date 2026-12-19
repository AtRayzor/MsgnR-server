namespace MessageR.Server.Api.Models.Abstract;

public interface IContractWithResourceId: IContractWithClaim
{
    string ResourceId { get;  }
}