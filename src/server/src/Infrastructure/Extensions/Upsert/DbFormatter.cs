using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata;
using Npgsql;
using NpgsqlTypes;
using ZLinq;

namespace MessageR.Server.Infrastructure.Extensions.Upsert;

internal static class DbFormatter
{
    public static object[] GetInsertValues<TEntity>(
        IEnumerable<TEntity> entities,
        IProperty[] propertiesToInsert
    )
        where TEntity : class
    {
        return entities
            .AsValueEnumerable()
            .SelectMany((e, idx) => GetEntityValues(propertiesToInsert, e, idx))
            .ToArray();
    }

    private static object[] GetEntityValues<TEntity>(
        IProperty[] propertiesToInsert,
        TEntity entity,
        int rowIndex
    )
    {
        var entityType = typeof(TEntity);
        var npgSqlParamType = typeof(NpgsqlParameter<>);

        return propertiesToInsert
            .AsValueEnumerable()
            .Select(
                object (prop, colIndex) =>
                {
                    var propertyInfo =
                        prop.PropertyInfo
                        ?? entityType.GetProperty(prop.Name)
                        ?? throw new InvalidOperationException(
                            "The property info could not be found."
                        );

                    var indexPosition = rowIndex * propertiesToInsert.Length + colIndex;
                    var paramName = $"@p{indexPosition}";
                    var value = propertyInfo.GetValue(entity);
                    var columnType = prop.GetColumnType();
                    var (valueType, isValueNullable, isEnum) = GetParamType(
                        propertyInfo.PropertyType
                    );
                    value = isEnum ? Convert.ChangeType(value, valueType) : value;
                    var paramType = npgSqlParamType.MakeGenericType(valueType);
                    var npgsqlType = ToNpgsqlDbType(columnType);
                    var param =
                        (NpgsqlParameter?)Activator.CreateInstance(paramType, paramName, npgsqlType)
                        ?? throw new InvalidOperationException();

                    var typedValueProp = paramType.GetProperty(
                        nameof(NpgsqlParameter<>.TypedValue)
                    )!;
                    typedValueProp.SetValue(param, value);

                    if (isValueNullable)
                    {
                        var isNullableProp = paramType.GetProperty("IsNullable")!;
                        isNullableProp.SetValue(param, true);
                    }

                    return param;
                }
            )
            .ToArray();
    }

    private static NpgsqlDbType? ToNpgsqlDbType(string normalizedDataTypeName)
    {
        var unqualifiedName = normalizedDataTypeName.AsSpan();
        if (unqualifiedName.IndexOf('.') is not -1 and var index)
            unqualifiedName = unqualifiedName.Slice(index + 1);

        return unqualifiedName switch
        {
            // Numeric types
            "int2" => NpgsqlDbType.Smallint,
            "int4" => NpgsqlDbType.Integer,
            "int8" => NpgsqlDbType.Bigint,
            "float4" => NpgsqlDbType.Real,
            "float8" => NpgsqlDbType.Double,
            "numeric" => NpgsqlDbType.Numeric,
            "money" => NpgsqlDbType.Money,

            // Text types
            "text" => NpgsqlDbType.Text,
            "xml" => NpgsqlDbType.Xml,
            "varchar" => NpgsqlDbType.Varchar,
            "bpchar" => NpgsqlDbType.Char,
            "name" => NpgsqlDbType.Name,
            "refcursor" => NpgsqlDbType.Refcursor,
            "jsonb" => NpgsqlDbType.Jsonb,
            "json" => NpgsqlDbType.Json,
            "jsonpath" => NpgsqlDbType.JsonPath,

            // Date/time types
            "timestamp" => NpgsqlDbType.Timestamp,
            "timestamptz" => NpgsqlDbType.TimestampTz,
            "date" => NpgsqlDbType.Date,
            "time" => NpgsqlDbType.Time,
            "timetz" => NpgsqlDbType.TimeTz,
            "interval" => NpgsqlDbType.Interval,

            // Network types
            "cidr" => NpgsqlDbType.Cidr,
            "inet" => NpgsqlDbType.Inet,
            "macaddr" => NpgsqlDbType.MacAddr,
            "macaddr8" => NpgsqlDbType.MacAddr8,

            // Full-text search types
            "tsquery" => NpgsqlDbType.TsQuery,
            "tsvector" => NpgsqlDbType.TsVector,

            // Geometry types
            "box" => NpgsqlDbType.Box,
            "circle" => NpgsqlDbType.Circle,
            "line" => NpgsqlDbType.Line,
            "lseg" => NpgsqlDbType.LSeg,
            "path" => NpgsqlDbType.Path,
            "point" => NpgsqlDbType.Point,
            "polygon" => NpgsqlDbType.Polygon,

            // UInt types
            "oid" => NpgsqlDbType.Oid,
            "xid" => NpgsqlDbType.Xid,
            "xid8" => NpgsqlDbType.Xid8,
            "cid" => NpgsqlDbType.Cid,
            "regtype" => NpgsqlDbType.Regtype,
            "regconfig" => NpgsqlDbType.Regconfig,

            // Misc types
            "bool" => NpgsqlDbType.Boolean,
            "bytea" => NpgsqlDbType.Bytea,
            "uuid" => NpgsqlDbType.Uuid,
            "varbit" => NpgsqlDbType.Varbit,
            "bit" => NpgsqlDbType.Bit,

            // Built-in range types
            "int4range" => NpgsqlDbType.IntegerRange,
            "int8range" => NpgsqlDbType.BigIntRange,
            "numrange" => NpgsqlDbType.NumericRange,
            "tsrange" => NpgsqlDbType.TimestampRange,
            "tstzrange" => NpgsqlDbType.TimestampTzRange,
            "daterange" => NpgsqlDbType.DateRange,

            // Built-in multirange types
            "int4multirange" => NpgsqlDbType.IntegerMultirange,
            "int8multirange" => NpgsqlDbType.BigIntMultirange,
            "nummultirange" => NpgsqlDbType.NumericMultirange,
            "tsmultirange" => NpgsqlDbType.TimestampMultirange,
            "tstzmultirange" => NpgsqlDbType.TimestampTzMultirange,
            "datemultirange" => NpgsqlDbType.DateMultirange,

            // Internal types
            "int2vector" => NpgsqlDbType.Int2Vector,
            "oidvector" => NpgsqlDbType.Oidvector,
            "pg_lsn" => NpgsqlDbType.PgLsn,
            "tid" => NpgsqlDbType.Tid,
            "char" => NpgsqlDbType.InternalChar,

            // Plugin types
            "citext" => NpgsqlDbType.Citext,
            "cube" => NpgsqlDbType.Cube,
            "lquery" => NpgsqlDbType.LQuery,
            "ltree" => NpgsqlDbType.LTree,
            "ltxtquery" => NpgsqlDbType.LTxtQuery,
            "hstore" => NpgsqlDbType.Hstore,
            "geometry" => NpgsqlDbType.Geometry,
            "geography" => NpgsqlDbType.Geography,

            _ when unqualifiedName.IndexOf("unknown") != -1 => !unqualifiedName.StartsWith(
                "_",
                StringComparison.Ordinal
            )
                ? NpgsqlDbType.Unknown
                : null,
            _ when unqualifiedName.StartsWith("_", StringComparison.Ordinal) => ToNpgsqlDbType(
                unqualifiedName[1..].ToString()
            )
                is { } elementNpgsqlDbType
                ? elementNpgsqlDbType | NpgsqlDbType.Array
                : null,
            // e.g. custom ranges, plugin types etc.
            _ => null,
        };
    }

    private static (Type, bool, bool) GetParamType(Type type)
    {
        if (!type.IsGenericParameter || type.GetGenericTypeDefinition() != typeof(Nullable<>))
        {
            return type.IsEnum ? (type.GetEnumUnderlyingType(), false, true) : (type, false, false);
        }

        var valueType = type.GetGenericArguments().Single();

        return type.IsEnum ? (type.GetEnumUnderlyingType(), true, true) : (type, true, false);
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
            "System.Text.Json.JsonDocument" or "System.Text.Json.JsonElement" => NpgsqlDbType.Jsonb,
            _ => throw new NotSupportedException(
                $"Type '{type}' is not supported for Upsert parameter mapping."
            ),
        };
    }
}
