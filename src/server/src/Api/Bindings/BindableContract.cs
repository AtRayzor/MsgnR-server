using System.Globalization;
using System.Reflection;
using System.Text.Json;
using System.Text.Json.Nodes;
using MessageR.Server.Api.Auth;
using MessageR.Server.Api.Models.Abstract;
using MessageR.Server.Core.Utils;
using Microsoft.Extensions.Primitives;

namespace MessageR.Server.Api.Bindings;

public abstract record BindableContract<TContract>
    where TContract : BindableContract<TContract>
{
    public static async ValueTask<TContract?> BindAsync(
        HttpContext httpContext,
        ParameterInfo parameterInfo
    )
    {
        string[] propertyNames =
        [
            .. parameterInfo.ParameterType.GetProperties().Select(p => p.Name),
        ];

        return await ClaimBinders.BindModelAsync<TContract>(httpContext, propertyNames);
    }
}

internal static class ClaimBinders
{
    public static async ValueTask<TContract?> BindModelAsync<TContract>(
        HttpContext httpContext,
        string[] propertyNames
    )
        where TContract : class
    {
        var bodyObject = await ParseBodyAsync(httpContext.Request.Body);

        if (
            propertyNames.Where(pn => Values.ClaimPropertyNames.Contains(pn)).ToArray() is
            { Length: > 0 } claimPropertyNames
        )
        {
            BindNamedClaims(httpContext, bodyObject, claimPropertyNames);
        }

        if (
            propertyNames.Contains(nameof(IContractWithClientInstallationId.ClientInstallationId))
            && httpContext.Request.Headers.TryGetValue("Client-Id", out var values)
            && values is [{ } clientInstallationId]
        )
        {
            bodyObject[nameof(clientInstallationId)] = JsonValue.Create(clientInstallationId);
        }

        try
        {
            return bodyObject.Deserialize<TContract>(options: Options.SerializerOptions);
        }
        catch
        {
            return null;
        }
    }

    public static void BindNamedClaims(
        HttpContext httpContext,
        JsonObject bodyObject,
        IEnumerable<string> claimPropertyNames
    )
    {
        foreach (var propertyName in claimPropertyNames)
        {
            switch (propertyName)
            {
                case nameof(IContractWithAccountId.AccountId):
                    {
                        if (
                            httpContext.User.AccountId
                            is not { IsEmptyOrWhiteSpace: false } accountId
                        )
                        {
                            throw new BadHttpRequestException("Unauthorized", statusCode: 401);
                        }

                        bodyObject[nameof(accountId)] = JsonValue.Create(accountId);
                    }
                    continue;
                case nameof(IContractWithUserId.UserId):
                    {
                        if (httpContext.User.UserId is not { IsEmptyOrWhiteSpace: false } userId)
                        {
                            throw new BadHttpRequestException("Unauthorized", statusCode: 401);
                        }

                        bodyObject[nameof(userId)] = JsonValue.Create(userId);
                    }
                    continue;
                case nameof(IContractWithResourceId.ResourceId):
                    {
                        if (httpContext.User.ResourceId is not { } resourceId)
                        {
                            return;
                        }

                        bodyObject[nameof(resourceId)] = JsonValue.Create(resourceId);
                    }
                    continue;
                case nameof(IContractWithClientInstallationId.ClientInstallationId):
                    {
                        if (httpContext.User.ClientId is not { } clientInstallationId)
                        {
                            return;
                        }

                        bodyObject[nameof(clientInstallationId)] = JsonValue.Create(
                            clientInstallationId
                        );
                    }
                    continue;
            }
        }
    }

    private static string ToPascalCamelCase(ReadOnlySpan<char> input)
    {
        if (input.IsEmpty)
        {
            return string.Empty;
        }

        Span<char> destination = stackalloc char[input.Length];
        destination[0] = char.ToLower(input[0], CultureInfo.InvariantCulture);

        if (input.Length > 1)
        {
            input[1..].CopyTo(destination[1..]);
        }

        return new string(destination);
    }

    private static async ValueTask<JsonObject> ParseBodyAsync(Stream body)
    {
        try
        {
            return await JsonNode.ParseAsync(body) switch
            {
                JsonObject obj => obj,
                null => new JsonObject(),
                _ => throw new InvalidOperationException(
                    "The request body is required tobe a JSON object."
                ),
            };
        }
        catch
        {
            return new JsonObject();
        }
    }
}

file static class Options
{
    public static JsonSerializerOptions SerializerOptions =>
        field ??= new JsonSerializerOptions(JsonSerializerDefaults.Web)
        {
            InferClosedTypePolymorphism = true,
            AllowOutOfOrderMetadataProperties = true,
        };
}

file static class Values
{
    public static string[] ClaimPropertyNames =>
        field ??= [
            nameof(IContractWithAccountId.AccountId),
            nameof(IContractWithUserId.UserId),
            nameof(IContractWithResourceId.ResourceId),
        ];
}
