using MsgnR.Server.Core.Values.Media;

namespace MsgnR.Server.Infrastructure.Media;

public abstract record MediaFileResponse(bool Succeeded);

public sealed record MediaFileSuccessResponse(bool Succeeded, MediaUrl Url)
    : MediaFileResponse(Succeeded);

public sealed record MediaFileFailureResponse(bool Succeeded, string ErrorMessage)
    : MediaFileResponse(Succeeded);
