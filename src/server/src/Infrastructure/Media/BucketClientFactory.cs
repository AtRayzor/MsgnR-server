using Amazon.Runtime;
using Amazon.S3;
using MessengeR.Server.Services.Media;
using Microsoft.Extensions.Configuration;

namespace MessageR.Server.Infrastructure.Media;

internal sealed class BucketClientFactory(IConfiguration config)
{
    public BucketClient Create(BucketKey bucketKey)
    {
        var connectionString =
            config.GetConnectionString("MessageRObjectStorage") ?? throw new ArgumentException("");
        var objectStorageSection = config.GetSection("ObjectStorage");
        var accessKey =
            objectStorageSection.GetValue<string>("AccessKey")
            ?? throw new InvalidOperationException();
        var secretKey = objectStorageSection.GetValue<string>("SecretKey");
        var bucketName =
            objectStorageSection.GetSection("Buckets").GetValue<string>(bucketKey.ToString())
            ?? throw new InvalidOperationException();
        var s3Config = new AmazonS3Config
        {
            ServiceURL = connectionString,
            ForcePathStyle = true,
            Timeout = TimeSpan.FromSeconds(5),
        };
        var credentials = new BasicAWSCredentials(accessKey, secretKey);

        var s3Client = new AmazonS3Client(credentials, s3Config);

        return new BucketClient(bucketName, s3Client) { BaseUrl = connectionString };
    }
}
