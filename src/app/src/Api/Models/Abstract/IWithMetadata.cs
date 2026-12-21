namespace MsgnR.Server.Api.Models.Abstract;

public interface IWithMetadata<out T>
    where T : notnull
{
    T Metadata { get; }
}
