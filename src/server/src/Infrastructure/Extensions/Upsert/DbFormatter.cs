using System.Reflection;
using Npgsql;
using NpgsqlTypes;
using ZLinq;

namespace Fyxr.Server.Infrastructure.Extensions.Upsert;

internal static class DbFormatter
{
    public static object[] GetInsertValues<TEntity>(
        IEnumerable<TEntity> entities,
        PropertyInfo[] properties,
        string[] insertProperties
    )
        where TEntity : class
    {
        var propertiesToInsertInfo = properties
            .AsValueEnumerable()
            .IntersectBy(insertProperties, prop => prop.Name)
            .OrderBy(prop => prop.Name)
            .ToArray();

        return entities
            .AsValueEnumerable()
            .SelectMany(
                (e, idx) => GetEntityValues(propertiesToInsertInfo, e, idx)
            )
            .ToArray();
    }

    private static object[] GetEntityValues<TEntity>(
        PropertyInfo[] propertiesToInsertInfo,
        TEntity entity,
        int rowIndex
    )
    {
        var npgSqlParamType = typeof(NpgsqlParameter<>);

        return propertiesToInsertInfo
            .AsValueEnumerable()
            .Select(
                object (prop, colIndex) =>
                {
                    var indexPosition =
                        rowIndex * propertiesToInsertInfo.Length + colIndex;
                    var paramName = $"@p{indexPosition}";
                    var value = prop.GetValue(entity);
                    var (valueType, isValueNullable, isEnum) = GetParamType(
                        prop.PropertyType
                    );

                    value = isEnum
                        ? Convert.ChangeType(value, valueType)
                        : value;

                    var paramType = npgSqlParamType.MakeGenericType(valueType);
                    var npgsqlType = MapToDbType(prop.PropertyType);
                    var param =
                        (NpgsqlParameter?)
                            Activator.CreateInstance(
                                paramType,
                                paramName,
                                npgsqlType
                            ) ?? throw new InvalidOperationException();

                    var typedValueProp = paramType.GetProperty(
                        nameof(NpgsqlParameter<>.TypedValue)
                    )!;
                    typedValueProp.SetValue(param, value);

                    if (isValueNullable)
                    {
                        var isNullableProp = paramType.GetProperty(
                            "IsNullable"
                        )!;
                        isNullableProp.SetValue(param, true);
                    }

                    return param;
                }
            )
            .ToArray();
    }

    private static (Type, bool, bool) GetParamType(Type type)
    {
        if (
            !type.IsGenericParameter
            || type.GetGenericTypeDefinition() != typeof(Nullable<>)
        )
        {
            return type.IsEnum
                ? (type.GetEnumUnderlyingType(), false, true)
                : (type, false, false);
        }

        var valueType = type.GetGenericArguments().Single();

        return type.IsEnum
            ? (type.GetEnumUnderlyingType(), true, true)
            : (type, true, false);
    }

    private static NpgsqlDbType MapToDbType(Type type)
    {
        // Unwrap Nullable<T>
        if (Nullable.GetUnderlyingType(type) is Type underlying)
        {
            type = underlying;
        }

        // Handle enums as integers by default
        if (type.IsEnum)
        {
            return NpgsqlDbType.Integer;
        }

        // Handle arrays (currently only byte[] is supported for simplicity)
        if (type.IsArray)
        {
            var elemType = type.GetElementType();
            if (elemType == typeof(byte))
            {
                return NpgsqlDbType.Bytea;
            }

            throw new NotSupportedException(
                $"Array type '{type}' is not supported for Upsert parameter mapping."
            );
        }

        // Common CLR type mappings
        if (type == typeof(bool))
            return NpgsqlDbType.Boolean;
        if (type == typeof(byte))
            return NpgsqlDbType.Smallint; // PostgreSQL has no unsigned byte, map to smallint
        if (type == typeof(sbyte))
            return NpgsqlDbType.Smallint;
        if (type == typeof(short))
            return NpgsqlDbType.Smallint;
        if (type == typeof(ushort) || type == typeof(int))
            return NpgsqlDbType.Integer;
        if (type == typeof(uint) || type == typeof(long))
            return NpgsqlDbType.Bigint;
        if (type == typeof(ulong))
            return NpgsqlDbType.Numeric; // exceeds bigint range, use numeric
        if (type == typeof(float))
            return NpgsqlDbType.Real;
        if (type == typeof(double))
            return NpgsqlDbType.Double;
        if (type == typeof(decimal))
            return NpgsqlDbType.Numeric;
        if (type == typeof(string))
            return NpgsqlDbType.Text;
        if (type == typeof(char))
            return NpgsqlDbType.Char;
        if (type == typeof(Guid))
            return NpgsqlDbType.Uuid;
        if (type == typeof(DateTime))
            return NpgsqlDbType.Timestamp;
        if (type == typeof(DateTimeOffset))
            return NpgsqlDbType.TimestampTz;
        if (type == typeof(TimeSpan))
            return NpgsqlDbType.Interval;
        if (type == typeof(byte[]) || type == typeof(ReadOnlyMemory<byte>))
            return NpgsqlDbType.Bytea;
        return type.FullName switch
        {
            "System.DateOnly" =>
                NpgsqlDbType.Date // .NET 6+
            ,
            "System.TimeOnly" =>
                NpgsqlDbType.Time // .NET 6+
            ,
            // JSON types (System.Text.Json)
            "System.Text.Json.JsonDocument" or "System.Text.Json.JsonElement" =>
                NpgsqlDbType.Jsonb,
            _ => throw new NotSupportedException(
                $"Type '{type}' is not supported for Upsert parameter mapping."
            ),
        };
    }
}
