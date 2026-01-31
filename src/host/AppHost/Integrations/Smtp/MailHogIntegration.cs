namespace AppHost.Integrations.Smtp;

public static class MailHogIntegration
{
    private const string MailHogImage = "mailhog/mailhog";
    extension(IDistributedApplicationBuilder applicationBuilder)
    {
        public IResourceBuilder<MailHogResource> AddMailHog(string name)
        {
            var resource = new MailHogResource(name);

            return applicationBuilder
                .AddResource(resource)
                .WithImage(MailHogImage)
                .WithEndpoint(
                    name: MailHogResource.SmtpRefName,
                    port: 1025,
                    targetPort: 1025,
                    scheme: "smtp"
                )
                .WithHttpEndpoint(name: MailHogResource.WebUiRefName, port: 8025, targetPort: 8025);
        }
    }
}
