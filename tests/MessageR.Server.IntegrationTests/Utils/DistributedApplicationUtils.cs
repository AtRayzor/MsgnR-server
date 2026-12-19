using Aspire.Hosting;
using Aspire.Hosting.ApplicationModel;
using Microsoft.Extensions.DependencyInjection;

namespace MessageR.Server.IntegrationTests.Utils;

public static class DistributedApplicationUtils
{
    extension(DistributedApplication app)
    {
        public IResource GetResource(string resourceName) =>
            app.GetResource<IResource>(resourceName);

        public TResource GetResource<TResource>(string resourceName)
            where TResource : IResource
        {
            var applicationModel =
                app.Services.GetRequiredService<DistributedApplicationModel>();

            if (applicationModel
                    .Resources
                    .OfType<TResource>()
                    .SingleOrDefault(r => string.Equals(
                            r.Name,
                            resourceName,
                            StringComparison.OrdinalIgnoreCase
                        )
                    ) is not { } foundResource)
            {
                throw new ArgumentException(
                    "The requested resource was not found."
                );
            }

            return foundResource;
        }

        public string GetEndpointUrl(
            string resourceName,
            string? endpointName = null
        )
        {
            var resource =
                app.GetResource<IResourceWithEndpoints>(resourceName);

            return GetEndpointOrDefault(resource, endpointName ?? "http")
                is { } endpoint
                ? endpoint.Url
                : throw new ArgumentException(
                    "The requested endpoint was not found."
                );
        }
    }

    private static EndpointReference? GetEndpointOrDefault(
        IResourceWithEndpoints resourceWithEndpoints,
        string endpointName
    ) => resourceWithEndpoints.GetEndpoint(
        endpointName,
        KnownNetworkIdentifiers.LocalhostNetwork
    ) is { IsAllocated: true } reference
        ? reference
        : null;
}