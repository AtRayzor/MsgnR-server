namespace MessengeR.Server.Services.Account.Messaging;

public interface IEmailServiceFactory
{
    public IEmailService Create(string messageKind);
}
