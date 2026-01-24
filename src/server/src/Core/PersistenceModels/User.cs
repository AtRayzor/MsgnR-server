using Microsoft.AspNetCore.Identity;

namespace MessageR.Server.Core.PersistenceModels;

public class User : IdentityUser<Guid>
{
    public virtual Account? Account { get; set; }
    public bool EmailModified { get; set; }
}
