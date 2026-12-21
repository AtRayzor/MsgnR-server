using System.Linq.Expressions;

namespace MsgnR.Server.Domain.Abstractions.Specs;

public interface IIncludes
{
    Expression[] IncludeExpressions { get; }
}
