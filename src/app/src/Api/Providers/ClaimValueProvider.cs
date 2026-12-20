using System.Security.Claims;
using Microsoft.AspNetCore.Mvc.ModelBinding;

namespace MessageR.Server.Api.Providers;

public class ClaimValueProvider(BindingSource bindingSource, ClaimsPrincipal claimsPrincipal)
    : BindingSourceValueProvider(bindingSource)
{
    public override bool ContainsPrefix(string prefix) =>
        claimsPrincipal.HasClaim(claim => claim.Type == prefix);

    public override ValueProviderResult GetValue(string key)
    {
        var claimValue = claimsPrincipal.FindFirstValue(key);
        return claimValue != null ? new ValueProviderResult(claimValue) : ValueProviderResult.None;
    }
}
