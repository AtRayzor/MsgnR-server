namespace MessageR.Server.Core.PersistenceModels;

public class Image : IDataPersistenceModel<Guid>
{
    public Guid Id { get; set; }
    public Guid? AccountId { get; set; }
    public virtual Account? Account { get; set; }
    public string? FileName { get; set; }
    public string? Extension { get; set; }
    public string? MimeType { get; set; }
    public string? Url { get; set; }
    public string? AltText { get; set; }
    public string? Description { get; set; }
    public DateTimeOffset CreatedAt { get; set; }
    public DateTimeOffset? UpdatedAt { get; set; }
}
