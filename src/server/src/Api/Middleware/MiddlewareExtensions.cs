namespace MessageR.Server.Api.Middleware;

public static class MiddlewareExtensions
{
    extension(IServiceCollection services)
    {
        public IServiceCollection AddAppMiddleware()
        {
            services.AddSingleton<LoggingMiddleware>();

            return services;
        }
    }

    extension(IApplicationBuilder app)
    {
        public IApplicationBuilder UseAppLogging()
        {
            app.UseMiddleware<LoggingMiddleware>();

            return app;
        }
    }
}
