using System.Collections.Concurrent;

namespace AppHost.Integrations.ObjectStorage;

public class ObjectStorageResource(
    string name,
    ParameterResource accessKeyParam,
    ParameterResource secretKeyParam
) : ContainerResource(name), IResourceWithConnectionString
{
    private const string ObjectStorageBaseRefName = "ObjectStorage";
    public const string DashboardReferenceName = "dashboard";
    public string ObjectStoreReferenceName => field ??= $"{Name}-{ObjectStorageBaseRefName}";
    public EndpointReference ObjectStoreEndpoint => field ??= new(this, ObjectStoreReferenceName);

    internal ParameterResource AccessKeyParam { get; set; } = accessKeyParam;
    internal ParameterResource SecretKeyParam { get; set; } = secretKeyParam;

    internal ConcurrentDictionary<string, BucketResource> BucketResourceMap => field ??= [];

    public ReferenceExpression ConnectionStringExpression =>
        ReferenceExpression.Create(
            $"http://{ObjectStoreEndpoint.Property(EndpointProperty.Host)}"
                + $":{ObjectStoreEndpoint.Property(EndpointProperty.Port)}"
        );
}
