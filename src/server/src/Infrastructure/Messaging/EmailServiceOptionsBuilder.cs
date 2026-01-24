using MessengeR.Server.Services.Account.Messaging;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;

namespace MessageR.Server.Infrastructure.Messaging;

/// <summary>
/// Configure email client service options.
/// </summary>
public interface IEmailServiceOptionsBuilder
{
    /// <summary>
    /// Add email service options from configurations.
    /// </summary>
    /// <param name="key">The key to reference.</param>
    /// <returns></returns>
    IEmailServiceOptionsBuilder AddEmailClientService(string key);
}

internal sealed class EmailServiceOptionsBuilder(IServiceProvider serviceProvider)
    : IEmailServiceOptionsBuilder
{
    private List<string> Keys => field ??= [];

    public IEmailServiceOptionsBuilder AddEmailClientService(string key)
    {
        Keys.Add(key);

        return this;
    }

    public Dictionary<string, EmailOptions> BuildOptions()
    {
        var optionsMap = new Dictionary<string, EmailOptions>();
        var configSections = serviceProvider
            .GetRequiredService<IConfiguration>()
            .GetSection("EmailClientOptions")
            .GetChildren();
        var configSectionMap = MapKeysToSections(configSections);

        foreach (var key in Keys)
        {
            if (!configSectionMap.TryGetValue(key, out var config))
            {
                throw new InvalidOperationException(
                    $"No configuration was found for the key '{key}'."
                );
            }

            var method =
                config.GetValue<SendEmailRequestMethod?>("Method")
                ?? SendEmailRequestMethod.RestApi;

            EmailOptions? options = method switch
            {
                SendEmailRequestMethod.RestApi => config.Get<RestApiEmailOptions>(),
                SendEmailRequestMethod.Smtp => config.Get<SmtpEmailOptions>(),
                _ => throw new InvalidOperationException(),
            };

            if (options is null)
            {
                throw new InvalidOperationException();
            }

            optionsMap.Add(key, options);
        }

        return optionsMap;
    }

    private IDictionary<string, IConfigurationSection> MapKeysToSections(
        IEnumerable<IConfigurationSection> sections
    )
    {
        return EnumerateSections(sections).ToDictionary();

        static IEnumerable<KeyValuePair<string, IConfigurationSection>> EnumerateSections(
            IEnumerable<IConfigurationSection> sections
        )
        {
            foreach (var configSection in sections)
            {
                if (configSection.Key is not { } key)
                {
                    throw new InvalidOperationException(
                        "No 'Key' was provided for the email client."
                    );
                }

                yield return new KeyValuePair<string, IConfigurationSection>(key, configSection);
            }
        }
    }
}
