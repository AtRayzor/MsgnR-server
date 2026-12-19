using AppHost.Integrations.Utils;

namespace AppHost.Integrations.ObjectStorage;

public class BucketResource(string name, ObjectStorageResource parent)
    : Resource(name),
        IResourceWithParent<ObjectStorageResource>,
        IResourceWithConnectionString
{
    public ObjectStorageResource Parent { get; } = parent;
    internal string NormalizedName => field ??= Name.ToKebabCase();

    public ReferenceExpression ConnectionStringExpression =>
        ReferenceExpression.Create($"{Parent.ConnectionStringExpression}/{NormalizedName}");
}
