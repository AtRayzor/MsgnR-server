using System.Net;
using System.Text.Json;
using Amazon.Auth.AccessControlPolicy;
using Amazon.Runtime;
using Amazon.S3;
using Amazon.S3.Model;

namespace AppHost.Integrations.ObjectStorage;

internal static class S3Client
{
    public static async Task StartS3Async(BucketResource resource, CancellationToken ct = default)
    {
        var connection =
            await resource.Parent.ConnectionStringExpression.GetValueAsync(ct)
            ?? throw new InvalidOperationException();
        var accessKey = await resource.Parent.AccessKeyParam.GetValueAsync(ct);
        var secretKey = await resource.Parent.SecretKeyParam.GetValueAsync(ct);

        using var s3Client = new AmazonS3Client(
            new BasicAWSCredentials(accessKey, secretKey),
            new AmazonS3Config
            {
                ServiceURL = connection,
                ForcePathStyle = true,
                Timeout = TimeSpan.FromSeconds(5),
            }
        );

        if (
            await s3Client.PutBucketAsync(resource.NormalizedName, ct)
            is not { HttpStatusCode: HttpStatusCode.OK or HttpStatusCode.NoContent }
        )
        {
            throw new AmazonS3Exception(
                $"No bucket with the requested name " + $"'{resource.Name}' was created."
            );
        }
    }

    public static async Task AllowPublicReadAccessAsync(
        string connection,
        string bucketName,
        string accessKey,
        string secretKey,
        CancellationToken ct
    )
    {
        using var s3Client = new AmazonS3Client(
            new BasicAWSCredentials(accessKey, secretKey),
            new AmazonS3Config
            {
                ServiceURL = connection,
                ForcePathStyle = true,
                Timeout = TimeSpan.FromSeconds(5),
            }
        );

        var policyObject = new
        {
            Version = "2012-10-17",
            Statement = (object[])
                [
                    new
                    {
                        Sid = "AddPerm",
                        Effect = "Allow",
                        Principal = "*",
                        Action = (string[])["s3:GetObject"],
                        Resource = (string[])[$"arn:aws:s3:::{bucketName}/*"],
                    },
                ],
        };

        await s3Client.PutBucketPolicyAsync(
            new PutBucketPolicyRequest
            {
                BucketName = bucketName,
                Policy = JsonSerializer.Serialize(policyObject),
            },
            ct
        );
    }
}
