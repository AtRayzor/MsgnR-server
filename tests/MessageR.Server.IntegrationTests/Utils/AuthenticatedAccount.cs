using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.IntegrationTests.Utils;

namespace MessageR.Server.IntegrationTests.Conversations;

public sealed record AuthenticatedAccount(
    string Base64AccountId,
    string Base64ResourceId,
    string Base64UserId,
    string AccessToken,
    TestUser User,
    Account Account
);
