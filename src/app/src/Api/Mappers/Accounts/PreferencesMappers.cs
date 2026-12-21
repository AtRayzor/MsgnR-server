using MsgnR.Server.Api.Models.Accounts;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Account.DTOs;

namespace MsgnR.Server.Api.Mappers.Accounts;

public static class StorePreferencesMapper
{
    extension(StorePreferencesCommand model)
    {
        public StorePreferencesCommandDto ToDto() =>
            new(
                AccountId: UserAccountId.FromBase64(model.AccountId),
                EncodedData: Base64EncodedData.CreateValueOrNull(model.Payload?.EncodedData)
                    is { } encoded
                    ? encoded
                    : Base64EncodedData.FromData("{}")
            );
    }

    extension(AccountPreferencesQuery model)
    {
        public AccountPreferencesQueryDto ToDto() => new(UserAccountId.FromBase64(model.AccountId));
    }

    extension(AccountPreferencesQueryResponse)
    {
        public static AccountPreferencesQueryResponse FromDto(
            AccountPreferencesQueryResponseDto dto
        ) => new(dto.EncodedData.Value);
    }
}
