namespace MessageR.Server.Api.Models.Abstract;

public interface IContractWithUserId: IContractWithClaim
{
    string UserId { get; }
}