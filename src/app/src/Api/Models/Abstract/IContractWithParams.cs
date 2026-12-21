namespace MsgnR.Server.Api.Models.Abstract;

public interface IContractWithParams<out T>
    where T : notnull
{
    T Params { get; }
}
