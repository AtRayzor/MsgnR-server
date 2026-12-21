using MsgnR.Server.Services.Account.Messaging;

namespace MsgnR.Server.Infrastructure.Messaging;

public interface IInternalEmailServiceFactory : IEmailServiceFactory
{
    IEmailService<TOption> Create<TOption>(string messageKind)
        where TOption : class, IEmailOptions;
}
