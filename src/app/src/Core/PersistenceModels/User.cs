using Microsoft.AspNetCore.Identity;
using MsgnR.Server.Core.PersistenceModels.Facets;

namespace MsgnR.Server.Core.PersistenceModels;

public class User : IdentityUser<Guid>, IEmailStatusFacet
{
    public virtual Account? Account { get; set; }
    public bool EmailModified { get; set; }
}
