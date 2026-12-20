namespace MessageR.Server.Core.Utils;

public static class GuidUtils
{
    extension(Guid guid)
    {
        public bool IsEmpty => guid == Guid.Empty;
    }
}
