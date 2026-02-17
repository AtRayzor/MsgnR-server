using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Infrastructure.Db;
using MessageR.Server.Infrastructure.Messaging;
using MessageR.Server.Infrastructure.Repositories;
using MessageR.Server.Infrastructure.Services;
using MessengeR.Server.Services;
using MessengeR.Server.Services.Account;
using MessengeR.Server.Services.Account.Messaging;
using MessengeR.Server.Services.Account.Services;
using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.AspNetCore.Identity;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Primitives;
using Microsoft.IdentityModel.Tokens;

namespace MessageR.Server.Infrastructure;

public static class InfrastructureServiceRegistration
{
    extension(IServiceCollection services)
    {
        public IServiceCollection AddAppAuthentication()
        {
            var serviceProvider = services.BuildServiceProvider();
            var configurations = serviceProvider.GetRequiredService<IConfiguration>();
            var jwtConfig =
                configurations.GetSection("Jwt").Get<JwtConfigSection>()
                ?? throw new InvalidOperationException();
            /*var lockoutOptions = SignInLockoutOptions.FromConfig(
                configurations
            );*/

            services
                .AddAuthentication(config =>
                {
                    config.DefaultAuthenticateScheme = JwtBearerDefaults.AuthenticationScheme;
                    config.DefaultChallengeScheme = JwtBearerDefaults.AuthenticationScheme;
                    config.DefaultForbidScheme = JwtBearerDefaults.AuthenticationScheme;
                    config.DefaultScheme = JwtBearerDefaults.AuthenticationScheme;
                })
                .AddJwtBearer(options =>
                {
                    options.TokenValidationParameters = new TokenValidationParameters
                    {
                        ValidateIssuer = false,
                        ValidateAudience = false,
                        ValidateLifetime = true,
                        ValidateIssuerSigningKey = false,
                        //ValidIssuer = jwtConfig.Issuer,
                        //ValidAudience = jwtConfig.Audience,
                        IssuerSigningKey = JwtService
                            .GetSigningCredentials(jwtConfig.SigningKey)
                            .Key,
                    };

                    options.Events = new JwtBearerEvents
                    {
                        OnMessageReceived = context =>
                        {
                            if (
                                !context.HttpContext.Request.Path.StartsWithSegments("/hub")
                                || !context.Request.Query.TryGetValue(
                                    "access_token",
                                    out var accessToken
                                )
                            )
                            {
                                return Task.CompletedTask;
                            }

                            context.Token = accessToken;

                            return Task.CompletedTask;
                        },
                    };
                });

            services.AddSingleton(JwtConfig.Register);

            services
                .AddIdentityCore<User>(options =>
                {
                    options.SignIn.RequireConfirmedEmail = true;
                    /*options.Lockout = new LockoutOptions
                    {
                        MaxFailedAccessAttempts = lockoutOptions.MaxAttempts,
                        DefaultLockoutTimeSpan =
                            lockoutOptions.ExpirationOffset,
                    };*/
                })
                .AddRoles<IdentityRole<Guid>>()
                .AddEntityFrameworkStores<MessageRDbContext>()
                .AddDefaultTokenProviders()
                .AddSignInManager<SignInManager<User>>();
            services.AddScoped<JwtService>();
            services.AddSingleton<AccountEmailMessagesFactory>();
            services.AddMessageEventChannel();

            return services;
        }

        public IServiceCollection AddAppAuthorization()
        {
            services.AddAuthorization();

            return services;
        }

        public IServiceCollection AddDatabase()
        {
            var serviceProvider = services.BuildServiceProvider();
            var config = serviceProvider.GetRequiredService<IConfiguration>();
            var connectionString =
                config.GetConnectionString("MessageRDb")
                ?? throw new InvalidOperationException("No DB connection string was configured.");

            services.AddDbContextFactory<MessageRDbContext>(options =>
                options.UseNpgsql(connectionString)
            );

            return services;
        }

        public IServiceCollection AddEmailMessages(Action<IEmailServiceOptionsBuilder> configure)
        {
            services.AddSingleton<IEmailServiceFactory>(sp =>
            {
                var optionsBuilder = new EmailServiceOptionsBuilder(sp);
                configure(optionsBuilder);
                var optionsMap = optionsBuilder.BuildOptions();

                return new EmailServiceFactory(optionsMap.AsReadOnly(), sp);
            });

            return services;
        }

        public IServiceCollection AddDomainRepositories()
        {
            services.AddScoped<IUserAccountRepository, UserAccountRepository>();
            services.AddScoped<IConversationRepository, ConversationRepository>();
            services.AddScoped(typeof(IReadRepository<>), typeof(ReadRepository<>));

            return services;
        }

        public IServiceCollection AddDataServices()
        {
            services.AddScoped<IUserDataService, UserDataService>();

            return services;
        }
    }
}
