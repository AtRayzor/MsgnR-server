using Microsoft.Extensions.DependencyInjection;

namespace MessageR.Server.Tools.EmailUtils;

public static class EmailUtilsServiceRegistration
{
    extension(IServiceCollection services)
    {
        public IServiceCollection AddMessageGenerator(Action<IMessageGeneratorBuilder> builder)
        {
            var builderCls = new MessageGeneratorBuilder();
            builder(builderCls);

            services.AddSingleton<IEmailMessageGenerator>(sp => new EmailMessageGenerator(
                sp,
                builderCls.Factories
            ));

            return services;
        }
    }
}
