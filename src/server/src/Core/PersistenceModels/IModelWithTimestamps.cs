namespace MessageR.Server.Core.PersistenceModels;

public interface IModelWithTimestamps
{
    DateTime CreatedAt { get; set; }
    DateTime? UpdatedAt { get; set; }
}
