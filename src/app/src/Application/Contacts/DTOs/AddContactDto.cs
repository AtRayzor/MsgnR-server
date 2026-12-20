using Mediator;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.AddressBook;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Contacts.DTOs;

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
