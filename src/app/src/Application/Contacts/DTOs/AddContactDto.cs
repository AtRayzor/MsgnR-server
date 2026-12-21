using Mediator;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.AddressBook;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Contacts.DTOs;

public sealed record AddContactCommandDto(UserAccountId AccountId, ContactId ContactId)
    : ICommand<UseCaseResult<AddContactCommandResponseDto>>;

public sealed record RemoveContactCommandDto(UserAccountId AccountId, ContactId ContactId)
    : ICommand<UseCaseResult<Unit>>;

public sealed record BlockAccountCommandDto(
    UserAccountId AccountId,
    BlockedAccountId BlockedAccountId
) : ICommand<UseCaseResult<Unit>>;

public sealed record UnblockAccountCommandDto(
    UserAccountId AccountId,
    BlockedAccountId BlockedAccountId
) : ICommand<UseCaseResult<Unit>>;
