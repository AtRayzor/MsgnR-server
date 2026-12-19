namespace MessageR.Server.Api.Tests.ModelSerialization;

/*public class CreateProfileEndpointModelSerializationTests
{
    [Fact]
    public void DeserializeToCreateProfileEndpointBody()
    {
        const string json =
            """{"givenName":"Jack","familyName":"Bauer","displayName":"Jack Bauer","phoneNumber":"(215) 342-9813","birthdate":"06/25/1958"}""";
        var expected = new CreateProfileRequestBody(
            "Jack",
            "Bauer",
            "Jack Bauer",
            "(215) 342-9813",
            "06/25/1958"
        );

        var deserialized = JsonSerializer.Deserialize<CreateProfileRequestBody>(
            json,
            jsonTypeInfo: AppJsonSerializerContext.Default.CreateProfileEndpointRequestBody
        );

        deserialized
            .Should()
            .Satisfy<CreateProfileRequestBody>(body => body.Should().BeEquivalentTo(expected));
    }
}*/
