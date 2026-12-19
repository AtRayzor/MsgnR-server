namespace MessageR.Server.Api.Models;

public sealed record ImageQueryResponse(
    string Id,
    string Url,
    string AltText,
    string Description
);
