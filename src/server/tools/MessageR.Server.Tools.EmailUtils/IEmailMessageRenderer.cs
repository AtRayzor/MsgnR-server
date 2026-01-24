namespace MessageR.Server.Tools.EmailUtils;

public interface IEmailMessageRenderer<in TModel> : IAsyncDisposable
    where TModel : notnull
{
    Task<string> Render(TModel model, IReadOnlyDictionary<string, object?>? parameters = null);
}
