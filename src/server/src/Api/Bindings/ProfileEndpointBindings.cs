using System.Reflection;
using System.Text.Json;
using MessageR.Server.Api.Auth;

// ReSharper disable once CheckNamespace
namespace MessageR.Server.Api.Models.Accounts;

public partial record CreateProfileEndpointRequestModel
{
    public static async ValueTask<CreateProfileEndpointRequestModel?> BindAsync(
        HttpContext context,
        ParameterInfo parameterInfo
    )
    {
        if (context.User.AccountId is not { } accountId)
        {
            return null;
        }

        try
        {
            var streamReader = new StreamReader(context.Request.Body);
            var bodyText = await streamReader.ReadToEndAsync();
            var body = JsonSerializer.Deserialize<CreateProfileEndpointRequestBody>(bodyText);

            return new CreateProfileEndpointRequestModel(accountId, body);
        }
        catch (Exception e)
        {
            // TODO Add logging.
            throw;
        }
    }
}
