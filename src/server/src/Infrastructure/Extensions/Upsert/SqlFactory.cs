using System.Linq.Expressions;
using Fyxr.Server.Infrastructure.Extensions.Upsert;
using MessageR.Server.Core.Utils;
using Npgsql;
using NpgsqlTypes;
using ZLinq;

namespace MessageR.Server.Infrastructure.Extensions.Upsert;

internal static class SqlFactory
{
    public static string RenderSqlTemplate(
        int rowCount,
        ref ResolvedProps resolvedProps,
        EntityInfo entityInfo,
        ParameterDefinition[][] parameterDefinitions,
        IReadOnlyDictionary<string, BinaryExpression> methodBinaryMap
    )
    {
        // Parameter collection for parameterized queries
        var parameters = new List<object?>();

        // Buffers for efficient string building
        Span<char> buffer = stackalloc char[1024];
        var builder = new StringBuilderLight(buffer);

        Span<char> binaryExpressionBuffer = stackalloc char[256];
        var binaryExpressionBuilder = new StringBuilderLight(binaryExpressionBuffer);

        // Prepare store identifier for column name resolution
        var columnPropertyMap = entityInfo.PropertyColumnMap;
        var tableName = entityInfo.TableName.ToString();
        var schema = entityInfo.Schema.ToString();

        // Build property name -> column name lookup
        var columns = GetColumnNames(columnPropertyMap, resolvedProps.ColumnProps);
        var matchOnColumns = GetColumnNames(columnPropertyMap, resolvedProps.MatchOnProps);
        var insertColumns = GetColumnNames(columnPropertyMap, resolvedProps.InsertProps);
        var updateColumns = GetColumnNames(columnPropertyMap, resolvedProps.UpdateProps);
        var propertyToColumn = entityInfo.PropertyColumnMap;

        // BEGIN MERGE TEMPLATE
        builder.Append("MERGE INTO ");
        WriteQualifiedName(ref builder, schema, tableName);
        builder.Append(" AS ");
        builder.Append("t");
        builder.AppendLine();

        // USING (VALUES ...) AS s (col1, col2, ...)
        builder.Append("USING (VALUES ");

        for (var i = 0; i < parameterDefinitions.Length; i++)
        {
            var row = parameterDefinitions[i];

            if (i > 0)
            {
                builder.Append(", ");
            }

            builder.Append("(");

            for (var j = 0; j < row.Length; j++)
            {
                var paramDef = row[j];
                var param = paramDef.Parameter;

                if (j > 0)
                {
                    builder.Append(", ");
                }

                builder.Append(param.ParameterName);

                if (param is NpgsqlParameter { NpgsqlDbType: NpgsqlDbType.Jsonb })
                {
                    builder.Append("::jsonb");
                }
            }

            builder.Append(")");
        }

        builder.Append(") AS s (");
        WriteDelimited(ref builder, columns, true);
        builder.Append(")");
        builder.AppendLine();

        // ON clause from MatchOn
        builder.Append("ON (");
        for (var i = 0; i < matchOnColumns.Length; i++)
        {
            var col = matchOnColumns[i];

            if (i > 0)
            {
                builder.Append(" AND ");
            }

            // t."col" = s."col"
            builder.Append("t.");
            WriteQuoted(ref builder, col);
            builder.Append(" = s.");
            WriteQuoted(ref builder, col);
        }
        builder.Append(")");
        builder.AppendLine();

        // WHEN MATCHED [AND <update condition>] THEN UPDATE SET ...
        builder.Append("WHEN MATCHED");
        if (methodBinaryMap.TryGetValue("UpdateCondition", out var updateExpr))
        {
            binaryExpressionBuilder = new StringBuilderLight(binaryExpressionBuffer);
            RenderBinaryExpressionParameterized(
                updateExpr,
                ref binaryExpressionBuilder,
                ResolveColumn,
                AddParameter
            );
            var cond = binaryExpressionBuilder.ToString();
            if (!string.IsNullOrWhiteSpace(cond))
            {
                builder.Append(" AND (");
                builder.Append(cond);
                builder.Append(")");
            }
        }
        builder.Append(" THEN");
        builder.AppendLine();
        builder.Append("  UPDATE SET ");
        for (var i = 0; i < updateColumns.Length; i++)
        {
            if (i > 0)
            {
                builder.Append(", ");
            }
            var col = updateColumns[i];
            WriteQuoted(ref builder, col);
            builder.Append(" = s.");
            WriteQuoted(ref builder, col);
        }
        builder.AppendLine();

        // WHEN NOT MATCHED [AND <insert condition>] THEN INSERT (...) VALUES (...)
        builder.Append("WHEN NOT MATCHED");
        if (methodBinaryMap.TryGetValue("InsertCondition", out var insertExpr))
        {
            binaryExpressionBuilder = new StringBuilderLight(binaryExpressionBuffer);
            RenderBinaryExpressionParameterized(
                insertExpr,
                ref binaryExpressionBuilder,
                ResolveColumn,
                AddParameter
            );
            var cond = binaryExpressionBuilder.ToString();
            if (!string.IsNullOrWhiteSpace(cond))
            {
                builder.Append(" AND (");
                builder.Append(cond);
                builder.Append(")");
            }
        }
        builder.Append(" THEN");
        builder.AppendLine();
        builder.Append("  INSERT (");
        WriteDelimited(ref builder, insertColumns, true);
        builder.Append(") VALUES (");
        // use values from source alias s
        for (var i = 0; i < insertColumns.Length; i++)
        {
            if (i > 0)
            {
                builder.Append(", ");
            }
            builder.Append("s.");
            WriteQuoted(ref builder, insertColumns[i]);
        }
        builder.Append(")");
        builder.AppendLine();
        builder.Append(";");

        return builder.ToString();

        static string[] GetColumnNames(
            IReadOnlyDictionary<string, string> columnPropertyMap,
            string[] intersectWith
        ) =>
            columnPropertyMap
                .AsValueEnumerable()
                .IntersectBy(intersectWith, kvp => kvp.Key)
                .OrderBy(kvp => kvp.Key)
                .Select(kvp => kvp.Value)
                .ToArray();

        // Helper to add parameter and return placeholder
        string AddParameter(object? value)
        {
            parameters.Add(value);
            return $"${parameters.Count}";
        }

        string ResolveColumn(string propName) =>
            propertyToColumn.GetValueOrDefault(propName, propName);
    }

    private static void RenderBinaryExpressionParameterized(
        Expression expression,
        ref StringBuilderLight builder,
        Func<string, string> resolveColumn,
        Func<object?, string> addParameter
    )
    {
        while (true)
        {
            // Normalize conversions
            expression = StripConvert(expression);

            switch (expression)
            {
                case BinaryExpression be:
                {
                    builder.Append("(");
                    RenderBinaryExpressionParameterized(
                        be.Left,
                        ref builder,
                        resolveColumn,
                        addParameter
                    );
                    builder.Append(" ");
                    builder.Append(GetSqlOperator(be));
                    builder.Append(" ");
                    RenderBinaryExpressionParameterized(
                        be.Right,
                        ref builder,
                        resolveColumn,
                        addParameter
                    );
                    builder.Append(")");
                    break;
                }
                case MemberExpression me:
                {
                    if (me.Expression is ParameterExpression)
                    {
                        // Treat member access on TEntity as source column s."Column"
                        builder.Append("s.");
                        WriteQuoted(ref builder, resolveColumn(me.Member.Name));
                    }
                    else
                    {
                        // Attempt to evaluate captured member value and parameterize it
                        var value = TryEvaluateExpression(me);
                        var paramPlaceholder = addParameter(value);
                        builder.Append(paramPlaceholder);
                    }

                    break;
                }
                case ConstantExpression ce:
                {
                    var paramPlaceholder = addParameter(ce.Value);
                    builder.Append(paramPlaceholder);
                    break;
                }
                case UnaryExpression { NodeType: ExpressionType.Not } ue:
                {
                    builder.Append("NOT ");
                    expression = ue.Operand;
                    continue;
                }
                case UnaryExpression ue2:
                {
                    expression = ue2.Operand;
                    continue;
                }
                default:
                {
                    // Fallback: try to evaluate and parameterize as literal
                    var value = TryEvaluateExpression(expression);
                    var paramPlaceholder = addParameter(value);
                    builder.Append(paramPlaceholder);
                    break;
                }
            }

            break;
        }
    }

    // Helpers
    private static void WriteQualifiedName(
        ref StringBuilderLight builder,
        string? schema,
        string table
    )
    {
        if (!string.IsNullOrEmpty(schema))
        {
            WriteQuoted(ref builder, schema);
            builder.Append(['.']);
        }
        WriteQuoted(ref builder, table);
    }

    private static void WriteQuoted(ref StringBuilderLight builder, string identifier)
    {
        builder.Append(['"']);
        builder.Append(identifier);
        builder.Append(['"']);
    }

    private static void WriteDelimited(
        ref StringBuilderLight builder,
        IEnumerable<string> identifiers,
        bool quote
    )
    {
        var first = true;
        foreach (var id in identifiers)
        {
            if (!first)
            {
                builder.Append(", ");
            }
            if (quote)
            {
                WriteQuoted(ref builder, id);
            }
            else
            {
                builder.Append(id);
            }
            first = false;
        }
    }

    private static Expression StripConvert(Expression expr)
    {
        while (
            expr
                is UnaryExpression
                {
                    NodeType: ExpressionType.Convert or ExpressionType.ConvertChecked
                } u
        )
        {
            expr = u.Operand;
        }
        return expr;
    }

    private static string GetSqlOperator(BinaryExpression be)
    {
        var op = be.NodeType;
        var leftIsNull = IsNullConstant(be.Left);
        var rightIsNull = IsNullConstant(be.Right);

        return op switch
        {
            ExpressionType.Equal => (leftIsNull || rightIsNull) ? "IS" : "=",
            ExpressionType.NotEqual => (leftIsNull || rightIsNull) ? "IS NOT" : "<>",
            ExpressionType.GreaterThan => ">",
            ExpressionType.GreaterThanOrEqual => ">=",
            ExpressionType.LessThan => "<",
            ExpressionType.LessThanOrEqual => "<=",
            ExpressionType.AndAlso => "AND",
            ExpressionType.OrElse => "OR",
            _ => throw new NotSupportedException($"Unsupported binary operator: {op}"),
        };
    }

    private static bool IsNullConstant(Expression e)
    {
        e = StripConvert(e);
        return e is ConstantExpression { Value: null };
    }

    private static object? TryEvaluateExpression(Expression e)
    {
        try
        {
            var lambda = Expression.Lambda(e);
            var del = lambda.Compile();
            return del.DynamicInvoke();
        }
        catch
        {
            return null;
        }
    }
}
