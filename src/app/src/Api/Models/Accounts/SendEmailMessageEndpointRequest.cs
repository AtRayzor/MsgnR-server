using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Accounts;

public sealed record SendEmailMessageRequestPayload(string? Email = null);

public sealed record SendEmailMessageRequest(SendEmailMessageRequestPayload Payload)
    : ICommandContract<SendEmailMessageRequestPayload>;
