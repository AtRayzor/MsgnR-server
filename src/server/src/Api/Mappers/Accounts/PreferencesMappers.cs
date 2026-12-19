using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;

namespace MessageR.Server.Api.Mappers.Accounts;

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
