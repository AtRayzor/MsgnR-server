namespace MessageR.Server.Api.Models.Abstract;

public interface IContractWithSubRequests<out TNew, out TUpdated>
{
    IEnumerable<TNew> New { get; }
    IEnumerable<TUpdated> Updated { get; }
}

public interface
    IContractWithSubRequests<out TNew, out TUpdated, out TDeleted> :
    IContractWithSubRequests<TNew, TUpdated>
{
    IEnumerable<TDeleted> SoftDeleted { get; }
}