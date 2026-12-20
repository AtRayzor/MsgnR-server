using MessengeR.Server.Services.Account.Messaging;
using Microsoft.Extensions.DependencyInjection;

namespace MessageR.Server.Infrastructure.Messaging;

internal sealed class EmailEmailServiceFactory(
    IServiceProvider serviceProvider,
    EmailOptionsFactory factory
) : IInternalEmailServiceFactory
{
    public IEmailService<TOptions> Create<TOptions>(string messageKind)
        where TOptions : class, IEmailOptions
    {
        var options = factory.GetOptions<TOptions>(messageKind);

        return (IEmailService<TOptions>)(
            TOptions.Method switch
            {
                SendEmailRequestMethod.RestApi => ActivatorUtilities.CreateInstance(
                    serviceProvider,
                    typeof(RestApiEmailService),
                    options
                ),
                SendEmailRequestMethod.Smtp => ActivatorUtilities.CreateInstance(
                    serviceProvider,
                    typeof(SmtpEmailService),
                    options
                ),
                SendEmailRequestMethod.Resend => ActivatorUtilities.CreateInstance(
                    serviceProvider,
                    typeof(ResendEmailService),
                    options
                ),
                _ => throw new ArgumentOutOfRangeException(),
            }
        );
    }

    IEmailService IEmailServiceFactory.Create(string messageKind) =>
#if DEBUG
        Create<SmtpEmailOptions>(messageKind);
#else
        Create<ResendEmailOptions>(messageKind);
#endif
}
