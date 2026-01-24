namespace MessageR.Server.Core.Values;

/// <summary>
/// Represents a file handle composed of a file name and extension.
/// </summary>
/// <param name="Name">The file name without extension.</param>
/// <param name="Extension">The file extension including the leading dot (e.g., ".png").</param>
public readonly record struct FileHandle(string Name, string Extension)
{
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
