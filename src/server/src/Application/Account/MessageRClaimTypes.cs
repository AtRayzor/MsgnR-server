using System.Diagnostics.CodeAnalysis;

namespace MessengeR.Server.Services.Account;

/// <summary>
/// Well-known claim type keys used across MessageR services for identity and authorization.
/// </summary>
public static class MessageRClaimTypes
{
    /// <summary>
    /// The application user's account identifier.
    /// </summary>
    public const string AccountId = "acc_id";

    public const string ReferenceId = "ref_id";

    public const string InstallationId = "inst_id";

    /// <summary>
    /// The application user's account number.
    /// </summary>
    public const string AccountNumber = "acc_no";

    /// <summary>
    /// The application user's account status.
    /// </summary>
    public const string AccountStatus = "acc_status";

    /// <summary>
    /// The application user identifier for the principal, stored under "uid".
    /// </summary>
    public const string UserId = "uid";

    /// <summary>
    /// A collection of the names of all the custom claim types for the
    /// application.
    /// </summary>
    [field: AllowNull, MaybeNull]
    public static string[] ClaimTypeNames =>
        field ??= [nameof(AccountId), nameof(AccountNumber), nameof(AccountStatus), nameof(UserId)];

    /// <summary>
    /// Gets the claim type value for a given well-known claim type name.
    /// </summary>
    /// <param name="name">The name of the well-known claim type, e.g., <c>AccountId</c>.</param>
    /// <returns>The short claim type key associated with the provided name.</returns>
    /// <exception cref="ArgumentOutOfRangeException">Thrown when the provided name does not match a known claim type.</exception>
    public static string GetClaimTypeByName(string name) =>
        name switch
        {
            nameof(AccountId) => AccountId,
            nameof(AccountNumber) => AccountNumber,
            nameof(AccountStatus) => AccountStatus,
            nameof(UserId) => UserId,
            _ => throw new ArgumentOutOfRangeException(
                nameof(name),
                $"No claim type found for name '{name}'."
            ),
        };

    /// <summary>
    /// Determines whether the provided name matches a known claim type name.
    /// </summary>
    /// <param name="name">The candidate claim type name to validate.</param>
    /// <returns><see langword="true"/> if the name is a recognized claim type; otherwise, <see langword="false"/>.</returns>
    public static bool IsValidClaimTyeName(string name) =>
        name
            is nameof(AccountId)
                or nameof(AccountNumber)
                or nameof(AccountStatus)
                or nameof(UserId);
}
