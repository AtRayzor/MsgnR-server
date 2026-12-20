using MessengeR.Server.Services.Account.Messaging;

namespace MessageR.Server.Infrastructure.Messaging;

public interface IInternalEmailServiceFactory : IEmailServiceFactory
{
    IEmailService<TOption> Create<TOption>(string messageKind)
        where TOption : class, IEmailOptions;
}
