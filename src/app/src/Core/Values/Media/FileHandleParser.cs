namespace MsgnR.Server.Core.Values.Media;

/// <summary>
/// Provides utilities for parsing file handles from strings.
/// </summary>
public static class FileHandleParser
{
    /// <summary>
    /// Parses a file handle from a span of characters in the format "name.ext".
    /// </summary>
    /// <param name="handle">The input span containing the file name and extension separated by a dot.</param>
    /// <returns>A <see cref="FileHandle"/> with the parsed name and extension.</returns>
    /// <exception cref="ArgumentException">Thrown when the input is empty or does not contain a valid extension.</exception>
    public static FileHandle ParseHandle(ReadOnlySpan<char> handle)
    {
        if (handle.IsEmpty)
        {
            throw new ArgumentException("The file handle is empty.", nameof(handle));
        }

        var index = handle.Length - 1;

        while (index > 0 && handle[index] is not '.')
        {
            index--;
        }

        if (index is 0 || index == handle.Length - 1)
        {
            throw new ArgumentException("The file has no extension.");
        }

        var name = handle[..index];
        var extension = handle[(index + 1)..];

        return FileHandle.Create(new string(name), new string(extension));
    }

    /// <summary>
    /// Adds parsing helpers to <see cref="FileHandle"/>.
    /// </summary>
    extension(FileHandle)
    {
        /// <summary>
        /// Parses a file handle from a string in the format "name.ext".
        /// </summary>
        /// <param name="handle">The input string containing the file name and extension separated by a dot.</param>
        /// <returns>A <see cref="FileHandle"/> with the parsed name and extension.</returns>
        /// <exception cref="ArgumentException">Thrown when the input is empty or does not contain a valid extension.</exception>
        public static FileHandle Parse(string handle) => ParseHandle(handle);
    }
}
