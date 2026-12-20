using MessageR.Server.Core.Values;
using MessageR.Server.Domain;
using MessageR.Server.Domain.AddressBook;
using MessengeR.Server.Services.Contacts.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Contacts.UseCases;

internal sealed class MatchContactQueryHandler(
    IReadRepository<MessageR.Server.Core.PersistenceModels.Account> readRepository
) : IUseCaseQueryHandler<MatchContactsQueryDto, IEnumerable<ContactQueryResponseDto>>
{
    public async ValueTask<UseCaseResult<IEnumerable<ContactQueryResponseDto>>> Handle(
        MatchContactsQueryDto query,
        CancellationToken cancellationToken
    )
    {
        try
        {
            var (emails, phoneNumbers) = Operations.GetQueryValues([.. query.Items]);
            var spec = MatchContactsQuerySpec.Create(emails, phoneNumbers);

            return (await readRepository.ReadManyAsync(spec, cancellationToken)).ToDtos().ToList();
        }
        catch (Exception e)
        {
            return e;
        }
    }
}

file static class Operations
{
    public static QueryValues GetQueryValues(ReadOnlySpan<MatchContactsQueryItem> items)
    {
        MatchContactsQueryItem[] itemsArray = [.. items];
        Span<Email> emails = new Email[itemsArray.Length];
        Span<PhoneNumber> phoneNumbers = new PhoneNumber[itemsArray.Length];
        var emailsIndex = 0;
        var phoneNumbersIndex = 0;

        foreach (var item in items)
        {
            if (item.Email is { Value: not null } email)
            {
                emails[emailsIndex++] = email;
            }

            if (item.Number is { Normalized: not null } phoneNumber)
            {
                phoneNumbers[phoneNumbersIndex++] = phoneNumber;
            }
        }

        return new QueryValues(
            Emails: [.. emails[..emailsIndex]],
            PhoneNumbers: [.. phoneNumbers[..phoneNumbersIndex]]
        );
    }
}

file readonly record struct QueryValues(
    IEnumerable<Email> Emails,
    IEnumerable<PhoneNumber> PhoneNumbers
);
