FROM mcr.microsoft.com/dotnet/aspnet:11.0 AS base
WORKDIR /app
EXPOSE 80

FROM mcr.microsoft.com/dotnet/sdk:11.0 AS restore
WORKDIR /workspace
COPY --parents src/**/*.Auth.csproj ./
COPY Directory.Build.props ./
RUN dotnet new sln -f slnx -n "MsgnR.Server"
RUN dotnet sln add src/**/*.csproj --include-references false
RUN dotnet restore

FROM restore AS build
WORKDIR /workspace
COPY --parents src/*.Auth/ ./
RUN dotnet build -c Release -o /build 

FROM build AS publish 
RUN dotnet publish -c Release -o /publish 

FROM base AS final
WORKDIR /app
COPY --from=publish /publish .
ENTRYPOINT ["dotnet", "MessageR.Server.Auth.dll"]
