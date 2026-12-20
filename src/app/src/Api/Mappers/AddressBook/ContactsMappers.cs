using MessageR.Server.Api.Models;
using MessageR.Server.Api.Models.AddressBook;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.AddressBook;
using MessengeR.Server.Services.Contacts.DTOs;

namespace MessageR.Server.Api.Mappers.AddressBook;

public static class ContactsMappers
{
    extension(MatchContactsQuery query)
    {
        public MatchContactsQueryDto ToDto() => new([.. query.Params.ToItems()]);
    }

    extension(IEnumerable<MatchContactsQueryParams> @params)
    {
        private IEnumerable<MatchContactsQueryItem> ToItems() =>
            @params.Select(i => new MatchContactsQueryItem(
                PhoneNumber.CreateOrNull(i.Number),
                Email.CreateValueOrNull(i.Email),
                ContactDisplayName.CreateValueOrNull(i.DisplayName)
            ));
    }

    extension(AddContactCommand command)
    {
        public AddContactCommandDto ToDto() =>
            new(
                AccountId: UserAccountId.FromBase64(command.AccountId),
                ContactId: ContactId.FromBase64(command.Payload.TargetId)
            );
    }

    extension(ContactsSearchQuery requestModel)
    {
        public ContactsSearchRequestDto ToDto() =>
            new(
                UserAccountId.FromBase64(requestModel.AccountId),
                SearchText.CreateValueOrNull(requestModel.Params.Q),
                requestModel.Params.SearchTypes
            );
    }

    extension(ContactQuery query)
    {
        public ContactQueryDto ToDto() =>
            new(
                AddressBookId.FromBase64(query.Params.AddressBookId),
                ContactId.FromBase64(query.Params.ContactId)
            );
    }

    extension(ContactsBulkQuery query)
    {
        public ContactsBulkQueryDto ToDto() =>
            new(
                AccountResourceId.FromBase64(query.ResourceId),
                DateTimeOffset.FromUnixTimeMilliseconds(query.Params.AfterTime)
            );
    }

    extension(ContactsQueryResponse)
    {
        public static ContactsQueryResponse FromDto(ContactQueryResponseDto dto) =>
            new(
                Id: dto.Id.ToBase64(),
                ResourceId: dto.ResourceId.ToBase64(),
                AddressBookId: dto.AddressBookId.ToBase64(),
                DisplayName: dto.DisplayName.Value,
                GivenName: dto.Name.GivenName,
                FamilyName: dto.Name.FamilyName,
                Email: dto.Email.Value,
                PhoneNumber: dto.PhoneNumber.FormatOrNull(),
                FallbackColor: dto.FallbackColor.Value,
                AvatarPhoto: dto.AvatarImage?.ToResponse()
            );

        public static IEnumerable<ContactsQueryResponse> FromDtos(
            IEnumerable<ContactQueryResponseDto> dtos
        ) => dtos.Select(ContactsQueryResponse.FromDto);
    }

    extension(RemoveContactCommand command) { }

    private static SearchType MapSearchType(string? searchType) =>
        searchType switch
        {
            "email" or "Email" or null => SearchType.Email,
            "name" or "Name" => SearchType.Name,
            "phone" or "Phone" => SearchType.Phone,
            _ => throw new ArgumentOutOfRangeException(nameof(searchType), searchType, null),
        };
}
