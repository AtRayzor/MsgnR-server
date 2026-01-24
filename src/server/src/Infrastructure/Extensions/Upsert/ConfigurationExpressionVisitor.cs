using System.Diagnostics.CodeAnalysis;
using System.Linq.Expressions;
using System.Reflection;

namespace Fyxr.Server.Infrastructure.Extensions.Upsert;

internal class ConfigurationExpressionVisitor<TEntity> : ExpressionVisitor
    where TEntity : class
{
    [field: AllowNull, MaybeNull]
    public Dictionary<string, List<PropertyInfo>> MethodToPropertiesMap =>
        field ??= [];

    [field: AllowNull, MaybeNull]
    public Dictionary<string, BinaryExpression> BinaryExpressionMap =>
        field ??= [];

    protected override Expression VisitMethodCall(MethodCallExpression node)
    {
        var visited = base.VisitMethodCall(node);
        var method = node.Method;

        if (
            method.DeclaringType?.Equals(typeof(AddOrUpdateOptions<TEntity>))
            is not true
        )
        {
            return visited;
        }

        // Support both direct lambda and quoted lambda arguments
        var lambda = node.Arguments.SingleOrDefault() switch
        {
            LambdaExpression le => le,
            UnaryExpression
            {
                NodeType: ExpressionType.Quote,
                Operand: LambdaExpression le
            } => le,
            _ => null,
        };

        if (lambda is null)
        {
            return visited;
        }

        var body = StripConvert(lambda.Body);

        switch (body)
        {
            case BinaryExpression binaryExpression:
            {
                BinaryExpressionMap[method.Name] = binaryExpression;

                break;
            }
            case MemberExpression { Member: PropertyInfo propertyInfo }:
            {
                MethodToPropertiesMap[method.Name] = [propertyInfo];

                break;
            }
            case NewExpression { Members: { Count: > 0 } members }:
            {
                var properties = members.OfType<PropertyInfo>();
                MethodToPropertiesMap[method.Name] = [.. properties];
                break;
            }
        }

        return visited;

        // Normalize potential boxing/conversions (e.g., Func<TEntity, object> causing Convert)
        static Expression StripConvert(Expression expr)
        {
            while (
                expr
                    is UnaryExpression
                    {
                        NodeType: ExpressionType.Convert
                            or ExpressionType.ConvertChecked
                    } u
            )
            {
                expr = u.Operand;
            }
            return expr;
        }
    }
}
