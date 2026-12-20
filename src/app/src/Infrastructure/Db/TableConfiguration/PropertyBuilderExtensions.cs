using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

namespace MessageR.Server.Infrastructure.Db.TableConfiguration;

internal static class PropertyBuilderExtensions
{
    extension(PropertyBuilder<DateTimeOffset> propertyBuilder)
    {
        public PropertyBuilder<DateTimeOffset> HasTimeStampWithoutTimeZoneColumType()
        {
            propertyBuilder
                .HasColumnType("timestamp without time zone")
                .HasConversion(
                    offset => DateTime.SpecifyKind(offset.UtcDateTime, DateTimeKind.Unspecified),
                    dt => new DateTimeOffset(DateTime.SpecifyKind(dt, DateTimeKind.Utc))
                );

            return propertyBuilder;
        }
    }

    extension(PropertyBuilder<DateTimeOffset?> propertyBuilder)
    {
        public PropertyBuilder<DateTimeOffset?> HasTimeStampWithoutTimeZoneColumType()
        {
            propertyBuilder
                .HasColumnType("timestamp without time zone")
                .HasConversion<DateTime?>(
                    offset =>
                        offset != null
                            ? DateTime.SpecifyKind(
                                offset.Value.UtcDateTime,
                                DateTimeKind.Unspecified
                            )
                            : null,
                    dt =>
                        dt != null
                            ? new DateTimeOffset(DateTime.SpecifyKind(dt.Value, DateTimeKind.Utc))
                            : null
                );

            return propertyBuilder;
        }
    }

    private static DateTime ConvertToDateTime(DateTimeOffset offset) =>
        offset != default
            ? DateTime.SpecifyKind(offset.DateTime, DateTimeKind.Unspecified)
            : DateTime.SpecifyKind(default, DateTimeKind.Unspecified);
}
