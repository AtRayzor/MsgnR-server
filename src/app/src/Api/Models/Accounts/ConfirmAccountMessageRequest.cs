using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Models.Accounts;

public class ConfirmAccountMessageRequest
{
    [FromQuery(Name = "client-id")]
    public string ClientId { get; set; } = null!;
}
