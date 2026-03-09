using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Models.Conversations;

public class MessagesQueryEndpointModel
{
    [FromRoute(Name = "id")]
    public required string ConversationId { get; set; }

    [FromQuery(Name = "after")]
    public long? After { get; set; }

    [FromQuery]
    public int? Start { get; set; }

    [FromQuery]
    public int? Take { get; set; }
}
