using Microsoft.AspNetCore.Mvc;

namespace MsgnR.Server.Api.Models;

public class EmailMessageRequestEndpointModel
{
    [FromBody]
    public string? Email { get; set; }
}
