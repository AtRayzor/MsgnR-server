using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models;

public closed record UploadImageRequestParams
{
    public closed record New(string OwningResourceId)
        : UploadImageRequestParams;

    public sealed record Updated(string Id) :
        UploadImageRequestParams;
}

public sealed record UploadImageRequestPayload(
    string FileName,
    string? AltText,
    string? Description,
    string Data
);

public sealed record UploadImageRequest<TParams>(
    string AccountId,
    TParams Params,
    UploadImageRequestPayload Payload
) : BindableContract<UploadImageRequest<TParams>>,
    IContractWithAccountId,
    IContractWithParams<TParams>,
    ICommandContract<UploadImageRequestPayload>
    where TParams : UploadImageRequestParams;