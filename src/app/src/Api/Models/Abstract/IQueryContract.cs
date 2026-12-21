namespace MsgnR.Server.Api.Models.Abstract;

public interface IQueryContract<out TParams> : IContractWithParams<TParams>
    where TParams : notnull;
