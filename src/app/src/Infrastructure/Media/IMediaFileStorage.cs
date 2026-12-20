using MessageR.Server.Core.Values;

namespace MessageR.Server.Infrastructure.Media;

public interface IMediaFileStorage
{
    Task<MediaFileResponse> SaveAsync(string data);
    Task<MediaFileResponse> UpdateAsync(MediaUrl url, string data);
}
