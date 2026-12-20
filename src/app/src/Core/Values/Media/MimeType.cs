namespace MessageR.Server.Core.Values;

/// <summary>
/// Represents a MIME type value (e.g., "image/png").
/// </summary>
/// <param name="Value">The MIME type string.</param>
public readonly record struct MimeType(string Value) : ISimpleValue<string>;
