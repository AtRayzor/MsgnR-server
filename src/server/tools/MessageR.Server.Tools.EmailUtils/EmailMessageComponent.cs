using System.Diagnostics.CodeAnalysis;
using Microsoft.AspNetCore.Components;

namespace MessageR.Server.Tools.EmailUtils;

public class EmailMessageComponent<TModel> : ComponentBase
    where TModel : notnull
{
    [Parameter]
    [field: AllowNull, MaybeNull]
    public TModel MessageModel
    {
        get => field ?? throw new InvalidOperationException("The message model has not been set.");
        set;
    }
}
