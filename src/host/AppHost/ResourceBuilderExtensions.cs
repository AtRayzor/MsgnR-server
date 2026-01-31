namespace AppHost;

internal static class ResourceBuilderExtensions
{
    extension<TResource>(IResourceBuilder<TResource> builder)
        where TResource : IResourceWithEndpoints
    {
        public IResourceBuilder<TResource> WithHttpEndpointPort(int port)
        {
            return builder.WithEndpoint(
                "http",
                ea =>
                {
                    ea.Port = port;
                }
            );
        }
    }
}
