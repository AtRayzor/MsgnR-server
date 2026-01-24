using System.Diagnostics.CodeAnalysis;
using Microsoft.Extensions.DependencyInjection;

namespace MessageR.Server.Tools.EmailUtils;

internal sealed class MessageGeneratorBuilder : IMessageGeneratorBuilder
{
    [field: AllowNull, MaybeNull]
    public Dictionary<Type, ObjectFactory> Factories => field ??= [];

    public IMessageGeneratorBuilder AddMessageType<TMessage, TComponent>()
        where TMessage : notnull
        where TComponent : EmailMessageComponent<TMessage>
    {
        var modelType = typeof(TMessage);
        var rendererType = typeof(EmailMessageRenderer<TMessage, TComponent>);
        var factory = ActivatorUtilities.CreateFactory(rendererType, []);
        Factories.Add(modelType, factory);

        return this;
    }
}
