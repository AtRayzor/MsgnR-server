namespace MessageR.Server.Api.Models;

public interface IBindsToAccountId
{
    string AccountId { get; init; }
}

public interface IBindsToBody<TBody>
    where TBody : class
{
    TBody? Body { get; init; }
}
