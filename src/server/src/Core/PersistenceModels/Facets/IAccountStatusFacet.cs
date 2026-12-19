namespace MessageR.Server.Core.PersistenceModels.Facets;

public interface IAccountStatusFacet
{
    DateTimeOffset? ActivatedAt { get; }
    DateTimeOffset? SuspendedAt { get; }
}

public interface IMutableAccountStatusFacet : IAccountStatusFacet
{
    new DateTimeOffset? ActivatedAt { get; set; }
    new DateTimeOffset? SuspendedAt { get; set; }

    DateTimeOffset? IAccountStatusFacet.ActivatedAt => ActivatedAt;
    DateTimeOffset? IAccountStatusFacet.SuspendedAt => SuspendedAt;
}

public interface IEmailStatusFacet
{
    bool EmailConfirmed { get; }
    bool EmailModified { get; }
}

public interface IMutableEmailStatusFacet : IEmailStatusFacet
{
    new bool EmailConfirmed { get; set; }
    new bool EmailModified { get; set; }

    bool IEmailStatusFacet.EmailConfirmed => EmailConfirmed;
    bool IEmailStatusFacet.EmailModified => EmailModified;
}

public interface IAccountStatusesFacet : IAccountStatusFacet, IEmailStatusFacet;
