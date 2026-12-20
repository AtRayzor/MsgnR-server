using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Models;

public class EmailMessageRequestEndpointModel
{
    [FromBody]
    public string? Email { get; set; }
}
