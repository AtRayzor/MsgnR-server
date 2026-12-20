using System.Linq.Expressions;

namespace MessageR.Server.Domain;

public interface IIncludes
{
    Expression[] IncludeExpressions { get; }
}
