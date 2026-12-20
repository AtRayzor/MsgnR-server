using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Accounts;

public sealed record SendEmailMessageRequestPayload(string? Email = null);

public sealed record SendEmailMessageRequest(
    SendEmailMessageRequestPayload Payload
) : ICommandContract<SendEmailMessageRequestPayload>;
