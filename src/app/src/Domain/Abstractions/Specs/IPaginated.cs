namespace MsgnR.Server.Domain.Abstractions.Specs;

public interface IPaginated<TModel>
    where TModel : class
{
    int Skip { get; }
    int Take { get; }
}
