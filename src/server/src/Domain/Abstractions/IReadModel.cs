using MessageR.Server.Core;

namespace MessageR.Server.Domain;

public interface IReadModel;

public interface IReadModel<out TId> : IReadModel
    where TId : notnull
{
    TId Id { get; }
}
