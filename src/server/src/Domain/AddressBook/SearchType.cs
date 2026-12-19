using System.Text.Json.Serialization;

namespace MessageR.Server.Domain.AddressBook;

[JsonConverter(typeof(JsonStringEnumConverter<SearchType>))]
public enum SearchType
{
    Email,
    Phone,
    Name,
}
