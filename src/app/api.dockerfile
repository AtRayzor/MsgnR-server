ARG BUILD_CONFIG

FROM mcr.microsoft.com/dotnet/aspnet:11.0 AS base
WORKDIR /app
EXPOSE 80

FROM mcr.microsoft.com/dotnet/sdk:11.0 AS restore
WORKDIR /workspace
COPY --parents tools/**/*.csproj ./
COPY --parents --exclude=src/**/*.Auth.csproj src/**/*.csproj ./
COPY Directory.Build.props ./
COPY templates/MsgnR.Template.slnx ./
RUN mv ./MsgnR.Template.slnx ./MsgnR.Server.slnx
RUN dotnet sln add src/**/*.csproj --include-references false
RUN dotnet sln add tools/**/*.csproj --include-references false
RUN ls -l ./
RUN dotnet restore

FROM restore AS build
ARG BUILD_CONFIG
ARG VERSION
WORKDIR /workspace
COPY --exclude=src/*.Auth src/ src/
COPY tools/ tools/
RUN dotnet build MsgnR.Server.slnx -c ${BUILD_CONFIG} -p:Version=${VERSION} -o /build 

FROM build AS publish 
ARG BUILD_CONFIG
RUN dotnet publish -c ${BUILD_CONFIG} -o /publish 
WORKDIR /publish

RUN grep -a -c "Staging" MessageR.Server.Api.dll && echo "built as Staging" || echo "NOT Staging"

FROM base AS final
ARG BUILD_CONFIG
ENV ASPNETCORE_ENVIRONMENT=${BUILD_CONFIG}
WORKDIR /app
COPY --from=publish /publish .
RUN grep -a -c "Staging" MessageR.Server.Api.dll && echo "built as Staging" || echo "NOT Staging"
ENTRYPOINT ["dotnet", "MsgnR.Server.Api.dll"]
