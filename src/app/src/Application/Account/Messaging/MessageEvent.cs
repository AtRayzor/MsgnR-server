namespace MessengeR.Server.Services.Account.Messaging;

public abstract record MessageEvent(AccountEmailMessageKind Kind, bool Successful);

public sealed record SuccessEvent(AccountEmailMessageKind Kind) : MessageEvent(Kind, true);

public sealed record FailureEvent(AccountEmailMessageKind Kind, string Message)
    : MessageEvent(Kind, false);
