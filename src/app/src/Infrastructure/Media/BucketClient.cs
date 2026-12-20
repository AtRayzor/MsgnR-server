using System.Net;
using Amazon.S3;
using Amazon.S3.Model;

namespace MessageR.Server.Infrastructure.Media;

public class BucketClient(string bucketName, AmazonS3Client s3Client)
{
    public string BucketName => bucketName;
    public required string BaseUrl { get; init; }
    public string BucketUrl => $"{BaseUrl}/{BucketName}";

    public async Task Put(string resourceName, Stream data, string? contentType = null)
    {
        ArgumentNullException.ThrowIfNull(contentType);

        await s3Client.PutObjectAsync(
            new PutObjectRequest
            {
                BucketName = bucketName,
                ContentType = contentType,
                Key = resourceName,
                InputStream = data,
            }
        );
    }

    public async Task Put(string resourceName, string data)
    {
        await s3Client.PutObjectAsync(
            new PutObjectRequest
            {
                BucketName = bucketName,
                ContentType = "text/plain",
                Key = resourceName,
                ContentBody = data,
            }
        );
    }

    public async Task<Stream> Get(string resourceName)
    {
        if (
            await s3Client.GetObjectAsync(
                new GetObjectRequest { BucketName = bucketName, Key = resourceName }
            )
            is not { HttpStatusCode: HttpStatusCode.OK, ResponseStream: { } stream }
        )
        {
            throw new InvalidOperationException();
        }

        return stream;
    }

    public async Task Delete(string resourceName)
    {
        await s3Client.DeleteObjectAsync(
            new DeleteObjectRequest { BucketName = bucketName, Key = resourceName }
        );
    }
}
