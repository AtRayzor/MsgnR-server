using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.AddressBook;

public record RemoveContactCommand(RemoveContactCommandParams Params)
    : IContractWithParams<RemoveContactCommandParams>;

public readonly record struct RemoveContactCommandParams(string ContactId);