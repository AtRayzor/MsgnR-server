using System.Text.Json.Serialization;

namespace MsgnR.Server.Domain.AddressBook;

[JsonConverter(typeof(JsonStringEnumConverter<SearchType>))]
public enum SearchType
{
    Email,
    Phone,
    Name,
}
