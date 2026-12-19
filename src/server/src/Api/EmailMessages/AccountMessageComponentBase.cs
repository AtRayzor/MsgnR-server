using MessageR.Server.Core.Utils;
using MessageR.Server.Tools.EmailUtils;

namespace MessageR.Server.Api.EmailMessages;

public abstract class AccountMessageComponentBase<TMessage> : EmailMessageComponent<TMessage>
    where TMessage : notnull
{
    protected static string LinkStyle => field ??= BuildLinkStyles();

    private static string BuildLinkStyles()
    {
        Span<char> buffer = stackalloc char[128];
        var builder = new StringBuilderLight(buffer);

        builder.Append("display: inline-block;");
        builder.Append("background-color: #44d1fa;");

        return builder.ToString();
    }
}
