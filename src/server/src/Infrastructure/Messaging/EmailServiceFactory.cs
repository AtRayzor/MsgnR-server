using System.Collections.ObjectModel;
using System.Runtime.InteropServices;
using MessengeR.Server.Services.Account.Messaging;
using Microsoft.Extensions.DependencyInjection;

namespace MessageR.Server.Infrastructure.Messaging;

/// <summary>
///
/// </summary>
/// <param name="emailOptionsMap"></param>
/// <param name="serviceProvider"></param>
public sealed class EmailServiceFactory(
    ReadOnlyDictionary<string, EmailOptions> emailOptionsMap,
    IServiceProvider serviceProvider
) : IEmailServiceFactory
{
    /// <summary>
    ///
    /// </summary>
    /// <param name="key"></param>
    /// <returns></returns>
    /// <exception cref="InvalidOperationException"></exception>
    /// <exception cref="InvalidOleVariantTypeException"></exception>
    public IEmailService Create(string key)
    {
        if (!emailOptionsMap.TryGetValue(key, out var options))
        {
            throw new InvalidOperationException(
                "No email client has been configured with the requested key."
            );
        }

        return options switch
        {
            RestApiEmailOptions restApiEmailOptions =>
                ActivatorUtilities.CreateInstance<RestApiEmailService>(
                    serviceProvider,
                    restApiEmailOptions
                ),
            SmtpEmailOptions smtpEmailOptions =>
                ActivatorUtilities.CreateInstance<SmtpEmailService>(
                    serviceProvider,
                    smtpEmailOptions
                ),
            _ => throw new InvalidOleVariantTypeException(),
        };
    }
}
