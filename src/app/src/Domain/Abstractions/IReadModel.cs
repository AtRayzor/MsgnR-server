namespace MsgnR.Server.Domain.Abstractions;

public interface IReadModel;

public interface IReadModel<out TId> : IReadModel
    where TId : notnull
{
    TId Id { get; }
}
