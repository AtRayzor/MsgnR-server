using MessageR.Server.Core.PersistenceModels;

namespace MessageR.Server.IntegrationTests.Utils;

public sealed record AuthenticatedAccount(
    string Base64AccountId,
    string Base64ResourceId,
    string Base64UserId,
    string AccessToken,
    TestUser User,
    Account Account
);
