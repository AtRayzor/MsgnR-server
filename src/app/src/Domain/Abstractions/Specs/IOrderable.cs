using System.Linq.Expressions;

namespace MsgnR.Server.Domain.Abstractions.Specs;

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
