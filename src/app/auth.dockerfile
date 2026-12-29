ARG BUILD_CONFIG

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
ARG BUILD_CONFIG
ARG VERSION
WORKDIR /workspace
COPY --parents src/*.Auth/ ./
RUN dotnet build -c ${BUILD_CONFIG} -p:Version=${VERSION} -o /build 

FROM build AS publish 
ARG BUILD_CONFIG
RUN dotnet publish -c ${BUILD_CONFIG} -o /publish 

FROM base AS final
WORKDIR /app
COPY --from=publish /publish .
ENTRYPOINT ["dotnet", "MsgnR.Server.Auth.dll"]
