namespace MessageR.Server.Tools.EmailUtils;

public interface IEmailMessageGenerator
{
    Task<string?> GenerateAsync<TModel>(TModel model)
        where TModel : notnull;
}
