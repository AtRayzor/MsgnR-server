using MessageR.Server.Auth.Clients;
using MessageR.Server.Auth.Components;
using MessageR.Server.Auth.Serialization;

var builder = WebApplication.CreateBuilder(args);

#if DEBUG
builder.AddServiceDefaults();
#endif

var apiUrl = builder.Configuration.GetValue<string>("ApiBaseUrl")
    ?? throw new InvalidOperationException("The no URL was provided for the API server.");

var apiVersion = builder.Configuration.GetValue<string>("ApiVersion")
    ?? throw new InvalidOperationException("The no version was provided for the API server.");

// Add services to the container.
builder.Services.AddRazorComponents();
builder.Services.AddHttpClient<EmailVerificationClient>(client =>
{
    client.BaseAddress = new Uri($"{apiUrl}/api/{apiVersion}/");
});

builder.Services.ConfigureHttpJsonOptions(opt =>
    opt.SerializerOptions.TypeInfoResolverChain.Add(SerializerContext.Default)
);

var app = builder.Build();

// Configure the HTTP request pipeline.
if (!app.Environment.IsDevelopment())
{
    app.UseExceptionHandler("/Error", createScopeForErrors: true);
    // The default HSTS value is 30 days. You may want to change this for production scenarios, see https://aka.ms/aspnetcore-hsts.
    app.UseHsts();
}
app.UseStatusCodePagesWithReExecute("/not-found", createScopeForStatusCodePages: true);
app.UseHttpsRedirection();

app.MapStaticAssets();
app.MapRazorComponents<App>();

app.Run();
