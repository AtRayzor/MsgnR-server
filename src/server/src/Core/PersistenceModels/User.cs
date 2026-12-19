using MessageR.Server.Core.PersistenceModels.Facets;
using Microsoft.AspNetCore.Identity;

namespace MessageR.Server.Core.PersistenceModels;

public class User : IdentityUser<Guid>, IEmailStatusFacet
{
    public virtual Account? Account { get; set; }
    public bool EmailModified { get; set; }
}
