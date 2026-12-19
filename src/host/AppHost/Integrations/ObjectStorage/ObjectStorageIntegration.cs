using Amazon.S3.Model;
using Microsoft.AspNetCore.Authentication;
using Microsoft.AspNetCore.Builder;

namespace AppHost.Integrations.ObjectStorage;

public static class ObjectStorageIntegration
{
    private const string Image = "rustfs/rustfs:latest";
    private const string DefaultAccessKey = "rustfsadmin";
    private const string DefaultSecretKey = "rustfsadmin";

    extension(IDistributedApplicationBuilder applicationBuilder)
    {
        public IResourceBuilder<ObjectStorageResource> AddObjectStorage(string name)
        {
            var resource = new ObjectStorageResource(
                name,
                new ParameterResource("AccessKey", _ => DefaultAccessKey),
                new ParameterResource("SecretKey", _ => DefaultSecretKey)
            );

            applicationBuilder.Eventing.Subscribe<ResourceReadyEvent>(
                resource,
                ResourceReadyEventHandler
            );

            return applicationBuilder
                .AddResource(resource)
                .WithImage(Image)
                .WithEndpoint(
                    name: resource.ObjectStoreReferenceName,
                    port: 9000,
                    targetPort: 9000,
                    scheme: "http"
                )
                .WithCredentials("rustfsadmin", "rustfsadmin");

            static async Task ResourceReadyEventHandler(
                ResourceReadyEvent @event,
                CancellationToken ct
            )
            {
                var resource = (ObjectStorageResource)@event.Resource;

                foreach (var (_, bucketResource) in resource.BucketResourceMap)
                {
                    var connection =
                        await resource.ConnectionStringExpression.GetValueAsync(ct)
                        ?? throw new InvalidOperationException();
                    var accessKey =
                        await resource.AccessKeyParam.GetValueAsync(ct)
                        ?? throw new InvalidOperationException();
                    var secretKey =
                        await resource.SecretKeyParam.GetValueAsync(ct)
                        ?? throw new InvalidObjectStateException();
                    await S3Client.StartS3Async(bucketResource, ct);
                    await S3Client.AllowPublicReadAccessAsync(
                        connection,
                        bucketResource.NormalizedName,
                        accessKey,
                        secretKey,
                        ct
                    );
                }
            }
        }
    }

    extension<T>(IResourceBuilder<T> resourceBuilder)
        where T : IResourceWithEnvironment
    {
        public IResourceBuilder<T> WithBucketReference(
            IResourceBuilder<BucketResource> bucketResourceBuilder
        ) =>
            resourceBuilder.WithEnvironment(async ctx =>
            {
                var resource = bucketResourceBuilder.Resource;
                var parentResource = bucketResourceBuilder.Resource.Parent;
                var accessKey =
                    await parentResource.AccessKeyParam.GetValueAsync(CancellationToken.None)
                    ?? throw new InvalidOperationException();
                var secretKey =
                    await parentResource.SecretKeyParam.GetValueAsync(CancellationToken.None)
                    ?? throw new InvalidOperationException();
                var connectionString =
                    await parentResource.ConnectionStringExpression.GetValueAsync(
                        CancellationToken.None
                    ) ?? throw new InvalidOperationException();
                ctx.EnvironmentVariables.TryAdd(
                    $"ConnectionStrings__{parentResource.Name}",
                    connectionString
                );
                ctx.EnvironmentVariables.Add("ObjectStorage__AccessKey", accessKey);
                ctx.EnvironmentVariables.Add("ObjectStorage__SecretKey", secretKey);
                ctx.EnvironmentVariables.Add(
                    $"ObjectStorage__Buckets__{resource.Name}",
                    resource.NormalizedName
                );
            });
    }

    extension(IResourceBuilder<ObjectStorageResource> resourceBuilder)
    {
        public IResourceBuilder<BucketResource> AddBucket(string name)
        {
            var resource = new BucketResource(name, resourceBuilder.Resource);

            resourceBuilder.Resource.BucketResourceMap.TryAdd(resource.Name, resource);

            return resourceBuilder.ApplicationBuilder.AddResource(resource);
        }

        public IResourceBuilder<ObjectStorageResource> WithCredentials(
            string accessKey,
            string secretKey
        )
        {
            resourceBuilder.Resource.AccessKeyParam = new ParameterResource(
                "AccessKey",
                _ => accessKey
            );
            resourceBuilder.Resource.SecretKeyParam = new ParameterResource(
                "SecretKey",
                _ => secretKey
            );

            return resourceBuilder.WithEnvironment(ctx =>
            {
                ctx.EnvironmentVariables.Remove("RUSTFS_ACCESS_KEY");
                ctx.EnvironmentVariables.Remove("RUSTFS_SECRET_KEY");
                ctx.EnvironmentVariables.Add("RUSTFS_ACCESS_KEY", accessKey);
                ctx.EnvironmentVariables.Add("RUSTFS_SECRET_KEY", secretKey);
            });
        }

        public IResourceBuilder<ObjectStorageResource> WithConsole() =>
            resourceBuilder
                .WithHttpEndpoint(
                    name: ObjectStorageResource.DashboardReferenceName,
                    port: 9001,
                    targetPort: 9001
                )
                .WithEnvironment("RUSTFS_CONSOLE_ENABLE", "true");

        public IResourceBuilder<ObjectStorageResource> WithDataVolume(string name) =>
            resourceBuilder.WithVolume(name, "/data");

        public IResourceBuilder<ObjectStorageResource> WithDataVolume() =>
            resourceBuilder.WithDataVolume("rustfs");
    }
}
