using System.Collections;
using System.Security.Claims;
using System.Text;
using AwesomeAssertions;
using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;
using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Api.Models.BulkQueries;
using MessageR.Server.Core.Utils;
using MessageR.Server.Infrastructure.Migrations;
using MessengeR.Server.Services.Account;
using Microsoft.AspNetCore.Http;
using Microsoft.IdentityModel.JsonWebTokens;

namespace MessageR.Server.Api.Tests.ModelBinding;

public class ModelBindingTests
{
    [Fact]
    public async Task BindsValidClaims()
    {
        var sub = Guid.Parse("1e6bfabe-e66f-47e1-a202-62859539ddcd").ToBase64();
        var resId = Guid.Parse("b24f952d-26be-4f14-a448-012fc7d6ec55").ToBase64();
        var user = new ClaimsPrincipal(
            new ClaimsIdentity([
                new(JwtRegisteredClaimNames.Sub, sub),
                new(MessageRClaimTypes.ReferenceId, resId),
            ])
        );

        var ctx = new DefaultHttpContext { User = user };
        var paramInfo = typeof(Params).GetMethods().First().GetParameters().First();

        var bound = await TestClaimsModel.BindAsync(ctx, paramInfo);

        bound
            .Should()
            .Satisfy<TestClaimsModel>(query =>
            {
                query.AccountId.Should().Be(sub);
                query.ResourceId.Should().Be(resId);
            });
    }

    [Fact]
    public async Task BindsClientId()
    {
        var clientId = Guid.Parse("1e6bfabe-e66f-47e1-a202-62859539ddcd").ToBase64();
        var ctx = new DefaultHttpContext();
        ctx.Request.Headers.Append("Client-Id", clientId);
        var paramInfo = typeof(Params)
            .GetMethod(nameof(Params.TestClientIdModelParamSource))!
            .GetParameters()
            .First();

        var result = await TestClientIdModel.BindAsync(ctx, paramInfo);
        result
            .Should()
            .Satisfy<TestClientIdModel>(model =>
            {
                model.ClientInstallationId.Should().Be(clientId);
            });
    }

    [Theory]
    [ClassData(typeof(CloseModelTestData))]
    public async Task BindsClosedModel(string json, TestClosedModel model)
    {
        Span<byte> buffer = stackalloc byte[2 * json.Length];
        Encoding.UTF8.TryGetBytes(json.AsSpan(), buffer, out var written);
        buffer = buffer[..written];

        using var body = new MemoryStream([.. buffer]);
        var ctx = new DefaultHttpContext { Request = { Body = body } };

        var paramInfo = typeof(Params)
            .GetMethod(nameof(Params.TestClientIdModelParamSource))!
            .GetParameters()
            .First();

        var result = await TestClosedModel.BindAsync(ctx, paramInfo);
        result.Should().Be(model);
    }
}

public class CloseModelTestData : IEnumerable<TheoryDataRow<string, TestClosedModel>>
{
    private const string Child1Json =
        $$"""{"value":10,"name":"Jack","$type":"{{nameof(TestClosedModel.Child1)}}"}""";
    private const string Child2Json =
        $$"""{"$type":"{{nameof(TestClosedModel.Child2)}}","flag":false,"value":3.14159}""";

    public IEnumerator<TheoryDataRow<string, TestClosedModel>> GetEnumerator()
    {
        yield return new TheoryDataRow<string, TestClosedModel>(
            Child1Json,
            new TestClosedModel.Child1(10, "Jack")
        );
        yield return new TheoryDataRow<string, TestClosedModel>(
            Child2Json,
            new TestClosedModel.Child2(false, 3.14159)
        );
    }

    IEnumerator IEnumerable.GetEnumerator()
    {
        return GetEnumerator();
    }
}

file sealed record TestClaimsModel(string AccountId, string ResourceId)
    : BindableContract<TestClaimsModel>,
        IContractWithAccountId,
        IContractWithResourceId;

file sealed record TestClientIdModel(string ClientInstallationId)
    : BindableContract<TestClientIdModel>,
        IContractWithClientInstallationId;

public closed record TestClosedModel : BindableContract<TestClosedModel>
{
    public sealed record Child1(int Value, string Name) : TestClosedModel;

    public sealed record Child2(bool Flag, double Value) : TestClosedModel;
}

file class Params
{
    public void TestClaimsModelParamSource(TestClaimsModel query) { }

    public void TestClientIdModelParamSource(TestClientIdModel query) { }

    public void TestClientClosedModelParamSource(TestClosedModel query) { }
}
