using MsgnR.Server.Core.Values.Media;

namespace MsgnR.Server.Infrastructure.Media;

public interface IMediaFileStorage
{
    Task<MediaFileResponse> SaveAsync(string data);
    Task<MediaFileResponse> UpdateAsync(MediaUrl url, string data);
}
