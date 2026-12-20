using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Accounts;

public record StorePreferencesCommandPayload(string EncodedData);

public record StorePreferencesCommand(
    string AccountId,
    StorePreferencesCommandPayload Payload
) : BindableContract<StorePreferencesCommand>, IContractWithAccountId,
    ICommandContract<StorePreferencesCommandPayload>;