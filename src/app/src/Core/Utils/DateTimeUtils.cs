namespace MsgnR.Server.Core.Utils;

public static class DateTimeUtils
{
    extension(DateTime dateTime)
    {
        public DateTime ToUnspecified() => DateTime.SpecifyKind(dateTime, DateTimeKind.Unspecified);
    }
}
