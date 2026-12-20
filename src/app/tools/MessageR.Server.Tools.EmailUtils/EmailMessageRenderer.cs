using System.Diagnostics.CodeAnalysis;
using Microsoft.AspNetCore.Components;
using Microsoft.AspNetCore.Components.Web;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Logging;

namespace MessageR.Server.Tools.EmailUtils;

internal sealed class EmailMessageRenderer<TModel, TComponent>(IServiceProvider serviceProvider)
    : IEmailMessageRenderer<TModel>,
        IAsyncDisposable
    where TModel : notnull
    where TComponent : EmailMessageComponent<TModel>
{
    [field: AllowNull, MaybeNull]
    private HtmlRenderer HtmlRenderer
    {
        get
        {
            if (field is not null)
            {
                return field;
            }

            var loggerFactory = serviceProvider.GetRequiredService<ILoggerFactory>();
            field = new HtmlRenderer(serviceProvider, loggerFactory);

            return field;
        }
    }

    public async Task<string> Render(
        TModel model,
        IReadOnlyDictionary<string, object?>? otherParams
    )
    {
        return await HtmlRenderer.Dispatcher.InvokeAsync(async () =>
        {
            var paramDictionary = new Dictionary<string, object?>
            {
                [nameof(EmailMessageComponent<>.MessageModel)] = model,
            };
            paramDictionary = PopulateParams(paramDictionary, otherParams);
            var parameters = ParameterView.FromDictionary(paramDictionary);
            var rendered = await HtmlRenderer.RenderComponentAsync<TComponent>(parameters);

            return rendered.ToHtmlString();
        });
    }

    private Dictionary<string, object?> PopulateParams(
        Dictionary<string, object?> paramsDictionary,
        IReadOnlyDictionary<string, object?>? paramsToAdd
    )
    {
        if (paramsToAdd is null)
        {
            return paramsDictionary;
        }

        foreach (var (name, param) in paramsToAdd)
        {
            if (name is "Message")
            {
                throw new ArgumentException("The parameter name 'Message' is reserved.");
            }

            paramsDictionary.Add(name, param);
        }

        return paramsDictionary;
    }

    public async ValueTask DisposeAsync()
    {
        await HtmlRenderer.DisposeAsync();
    }
}
