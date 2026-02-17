namespace MessageR.Server.Domain;

public interface IPaginated<TModel>
    where TModel : class
{
    int Skip { get; }
    int Take { get; }
}
