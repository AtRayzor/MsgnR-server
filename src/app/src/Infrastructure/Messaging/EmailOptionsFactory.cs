using MessengeR.Server.Services.Account.Messaging;
using Microsoft.Extensions.Configuration;

namespace MessageR.Server.Infrastructure.Messaging;

internal class EmailOptionsFactory(IConfiguration config)
{
    private IConfigurationSection EmailSection => field ??= config.GetSection("Email");

    private Dictionary<Type, Dictionary<string, IEmailOptions>> Cached => field ??= [];

    public TOptions GetOptions<TOptions>(string group)
        where TOptions : class, IEmailOptions
    {
        if (
            Cached.GetValueOrDefault(typeof(TOptions)) is { Count: > 0 } cachedOptionsMap
            && cachedOptionsMap.GetValueOrDefault(group) is TOptions cachedOptions
        )
        {
            return cachedOptions;
        }

        var method = TOptions.Method.ToString();

        if (EmailSection.GetSection($"{method}:{group}").Get<TOptions>() is not { } options)
        {
            throw new InvalidOperationException(
                $"No email options were provided which correspond to the requested method '{method}'"
                    + $" and key '{group}', or the options were not valid."
            );
        }

        var optionType = typeof(TOptions);
        Cached.TryAdd(optionType, []);
        Cached[optionType].Add(group, options);

        return options;
    }
}
