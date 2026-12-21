using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Accounts;

public record StorePreferencesCommandPayload(string EncodedData);

public record StorePreferencesCommand(string AccountId, StorePreferencesCommandPayload Payload)
    : BindableContract<StorePreferencesCommand>,
        IContractWithAccountId,
        ICommandContract<StorePreferencesCommandPayload>;
