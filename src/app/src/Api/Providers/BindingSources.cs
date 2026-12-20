using Microsoft.AspNetCore.Mvc.ModelBinding;

namespace MessageR.Server.Api.Providers;

public class BindingSources
{
    public static BindingSource Claim =>
        field ??= new BindingSource(
            "Claim",
            "BindingSource_Claim",
            isGreedy: false,
            isFromRequest: true
        );
}
