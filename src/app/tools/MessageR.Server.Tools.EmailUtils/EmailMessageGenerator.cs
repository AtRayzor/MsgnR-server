using Microsoft.Extensions.DependencyInjection;

namespace MessageR.Server.Tools.EmailUtils;

internal sealed class EmailMessageGenerator(
    IServiceProvider serviceProvider,
    IReadOnlyDictionary<Type, ObjectFactory> factories
) : IEmailMessageGenerator
{
    public async Task<string?> GenerateAsync<TModel>(TModel model)
        where TModel : notnull
    {
        if (!factories.TryGetValue(typeof(TModel), out var factory))
        {
            return null;
        }

        if (factory.Invoke(serviceProvider, []) is not IEmailMessageRenderer<TModel> renderer)
        {
            throw new InvalidOperationException(
                $"The factory for type {typeof(TModel)} is not "
                    + $"assignable to IEmailMessageRenderer<TModel>."
            );
        }

        var rendered = await renderer.Render(model);
        await renderer.DisposeAsync();

        return rendered;
    }
}
