using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Models.Accounts;

public sealed partial record SendEmailMessageEndpointRequestBody(string? Email = null);

public class SendEmailMessageEndpointRequestModel
{
    [FromBody]
    private SendEmailMessageEndpointRequestBody? Body { get; set; }
}
