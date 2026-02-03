using System.Text.Json;
using System.Text.Json.Serialization;
using MessageR.Server.Api.Models.Accounts;

namespace MessageR.Server.Api.Models;

[JsonSourceGenerationOptions(JsonSerializerDefaults.Web, PropertyNameCaseInsensitive = true)]
[JsonSerializable(typeof(CreateProfileEndpointRequestBody))]
[JsonSerializable(typeof(CreateProfileEndpointResponseModel))]
public partial class AppJsonSerializerContext : JsonSerializerContext;
