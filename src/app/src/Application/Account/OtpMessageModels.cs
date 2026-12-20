namespace MessengeR.Server.Services.Account;

public readonly record struct VerifyAccountMessageModel(string Href);

public readonly record struct ResetPasswordMessageModel(string Href);
