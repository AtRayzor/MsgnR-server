namespace MessageR.Server.Tools.EmailUtils;

public interface IMessageGeneratorBuilder
{
    IMessageGeneratorBuilder AddMessageType<TMessage, TComponent>()
        where TMessage : notnull
        where TComponent : EmailMessageComponent<TMessage>;
}
