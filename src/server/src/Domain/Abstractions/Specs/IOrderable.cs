using System.Linq.Expressions;

namespace MessageR.Server.Domain;

public enum OrderDirection
{
    Ascending,
    Descending,
}

public interface IOrderable<TModel>
    where TModel : class
{
    OrderDirection Direction { get; }
    Expression<Func<TModel, object>>? OrderBy { get; }
}
