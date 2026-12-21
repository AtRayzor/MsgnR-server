namespace MsgnR.Server.Core.Values.Media;

/// <summary>
/// Represents a file handle composed of a file name and extension.
/// </summary>
/// <param name="Name">The file name without extension.</param>
/// <param name="Extension">The file extension including the leading dot (e.g., ".png").</param>
public readonly record struct FileHandle(string Name, string Extension)
{
    public MimeType GetMimeType() =>
        Extension switch
        {
            "png" => MimeType.CreateValue("image/png"),
            "jpeg" or "jpg" => MimeType.CreateValue("image/jpeg"),
            "webp" => MimeType.CreateValue("image/webp"),
            "gif" => MimeType.CreateValue("image/gif"),
            _ => throw new InvalidOperationException(
                $"The file extension '{Extension}' is not associated with a supported MIME type."
            ),
        };

    /// <summary>
    /// Creates a new <see cref="FileHandle"/> value.
    /// </summary>
    /// <param name="name">The file name without extension.</param>
    /// <param name="extension">The file extension (e.g., ".jpg").</param>
    /// <returns>A new <see cref="FileHandle"/>.</returns>
    public static FileHandle Create(string name, string extension) => new(name, extension);

    /// <summary>
    /// Renders the full file name including the extension.
    /// </summary>
    /// <returns>The file name.</returns>
    public string ToFileName() => $"{Name}.{Extension}";
}
