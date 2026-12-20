using System.Linq.Expressions;

namespace MessageR.Server.Core.Utils;

public static class ExpressionUtils
{
    public static Expression<Func<T, bool>> And<T>(
        Expression<Func<T, bool>> left,
        Expression<Func<T, bool>> right
    )
    {
        var param = Expression.Parameter(typeof(T));
        var body = Expression.AndAlso(
            Expression.Invoke(left, param),
            Expression.Invoke(right, param)
        );

        return Expression.Lambda<Func<T, bool>>(body, param);
    }

    extension<T>(Expression<Func<T, bool>>)
    {
        public static Expression<Func<T, bool>> operator &(
            Expression<Func<T, bool>> left,
            Expression<Func<T, bool>> right
        ) => And(left, right);
    }
}
