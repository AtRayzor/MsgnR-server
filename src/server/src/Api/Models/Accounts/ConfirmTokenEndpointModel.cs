using MessengeR.Server.Services.Account;
using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Models.Accounts;

public class ConfirmTokenEndpointModel
{
    [FromRoute]
    public required string Kind { get; set; }

    [FromQuery]
    public required string Code { get; set; }

    [FromQuery]
    public required string Email { get; set; }
}
