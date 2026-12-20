using System.IdentityModel.Tokens.Jwt;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Utils;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.AddressBook;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Installation;
using MessageR.Server.Domain.Messages;
using MessageR.Server.Infrastructure.Db;
using MessageR.Server.Infrastructure.Media;
using MessageR.Server.Infrastructure.Messaging;
using MessageR.Server.Infrastructure.Repositories;
using MessengeR.Server.Services.Account;
using MessengeR.Server.Services.Account.Messaging;
using MessengeR.Server.Services.Media;
using MessengeR.Server.Services.Notifications;
using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.AspNetCore.Identity;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;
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
            var (jwtIssuer, jwtAudience, jwtSigningKey) = configurations
                .GetSection("Jwt:Default")
                .Get<JwtConfigSection>()
                is {
                    Issuer: (null or { IsEmpty: false }) and var iss,
                    Audience: (null or { IsEmpty: false }) and var aud,
                    SigningKey: { } sk
                }
                ? (iss, aud, sk)
                : throw new InvalidOperationException("No JWT config was provided.");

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
                    options.MapInboundClaims = false;
                    options.TokenValidationParameters = new TokenValidationParameters
                    {
                        ValidateIssuer = jwtIssuer is not null,
                        ValidateAudience = jwtAudience is not null,
                        ValidateLifetime = true,
                        ValidateIssuerSigningKey = true,
                        ValidIssuer = jwtIssuer,
                        ValidAudience = jwtAudience,
                        IssuerSigningKey = JwtService.GetSigningCredentials(jwtSigningKey).Key,
                        NameClaimType = MessageRClaimTypes.InstallationId,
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

            services.AddSingleton<JwtConfigFactory>();

            services
                .AddIdentityCore<User>(options =>
                {
                    options.Password = new PasswordOptions
                    {
                        RequireDigit = false,
                        RequiredLength = 0,
                        RequireLowercase = false,
                        RequireUppercase = false,
                        RequireNonAlphanumeric = false,
                        RequiredUniqueChars = 0,
                    };
                    options.ClaimsIdentity.UserIdClaimType = JwtRegisteredClaimNames.Sub;
                    options.ClaimsIdentity.UserNameClaimType = MessageRClaimTypes.InstallationId;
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
            var connectionString = config.GetConnectionString("MessageRDb")
                ?? throw new InvalidOperationException("No DB connection string was configured.");

            services.AddDbContextFactory<MessageRDbContext>(options =>
                options.UseNpgsql(connectionString)
            );

            return services;
        }

        public IServiceCollection AddEmailMessages()
        {
            services.AddSingleton<EmailOptionsFactory>();
            services.AddSingleton<IInternalEmailServiceFactory, EmailEmailServiceFactory>();
            services.AddSingleton<IEmailServiceFactory>(sp =>
                sp.GetRequiredService<IInternalEmailServiceFactory>()
            );

            return services;
        }

        public IServiceCollection AddMediaServices()
        {
            services.AddSingleton<BucketClientFactory>();
            services.AddSingleton<IImageService, ImageService>();

            return services;
        }

        public IServiceCollection AddMessages()
        {
            services.AddScoped<INotificationService, INotificationService>();

            return services;
        }

        public IServiceCollection AddRepositories()
        {
            services.AddScoped<IAddressBookRepository, AddressBookRepository>();
            services.AddScoped<IUserAccountRepository, UserAccountRepository>();
            services.AddScoped<IConversationRepository, ConversationRepository>();
            services.AddScoped(typeof(IReadRepository<>), typeof(ReadRepository<>));
            services.AddScoped(typeof(ImageRepository<,>));
            services.AddScoped<IAppInstallationRepository, AppIntegrationRepository>();
            services.AddScoped<IMessageRepository, MessageRepository>();

            return services;
        }
    }
}
