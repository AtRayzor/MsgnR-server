namespace MsgnR.Server.Services.Account;

public closed record RegistrationCredentials;

public sealed record PasswordCredentials(string Password, string RepeatedPassword)
    : RegistrationCredentials;
