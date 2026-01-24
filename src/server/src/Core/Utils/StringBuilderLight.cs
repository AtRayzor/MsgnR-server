namespace MessageR.Server.Core.Utils;

/// <summary>
/// A lightweight, stack-friendly string builder that accumulates characters into an internal
/// resizable buffer and can return the written contents as a span or string.
/// </summary>
public ref struct StringBuilderLight()
{
    private const int DefaultBufferLength = 1024;
    private Span<char> _internalBuffer = new char[DefaultBufferLength];
    private int _bufferIndex;

    /// <summary>
    /// Initializes a new instance of the <see cref="StringBuilderLight"/> struct with the default buffer size.
    /// </summary>
    public StringBuilderLight(Span<char> initialBuffer)
        : this()
    {
        _internalBuffer = initialBuffer;
    }

    /// <summary>
    /// The number of characters written to the buffer so far.
    /// </summary>
    public int BytesWritten => _bufferIndex;

    /// <summary>
    ///  Append a single character to the buffer.
    /// </summary>
    /// <param name="inputChar">The character to append</param>
    public void Append(char inputChar)
    {
        Resize(_bufferIndex + 1);
        _internalBuffer[_bufferIndex++] = inputChar;
    }

    /// <summary>
    /// Appends the specified characters to the buffer.
    /// </summary>
    /// <param name="input">The characters to append.</param>
    public void Append(ReadOnlySpan<char> input)
    {
        var updatedLength = _bufferIndex + input.Length;
        Resize(updatedLength);
        input.CopyTo(_internalBuffer[_bufferIndex..]);
        _bufferIndex = updatedLength;
    }

    /// <summary>
    /// Appends a 32-bit signed integer representation to the buffer.
    /// Handles negative values (including <see cref="int.MinValue"/>).
    /// </summary>
    /// <param name="value">The integer to append.</param>
    public void Append(int value)
    {
        // Fast path for single digit non-negative numbers.
        if (value is >= 0 and < 10)
        {
            Append((char)('0' + value));

            return;
        }

        // Allocate enough for sign + 10 digits of Int32.
        Span<char> tmp = stackalloc char[11];
        var pos = tmp.Length;

        var negative = value < 0;
        var unsignedValue = !negative ? (uint)value : (uint)(-(long)value);

        while (unsignedValue is not 0)
        {
            var digit = (char)('0' + (unsignedValue % 10));
            tmp[--pos] = digit;
            unsignedValue /= 10;
        }

        if (negative)
        {
            tmp[--pos] = '-';
        }

        var slice = tmp[pos..];
        var updatedLength = _bufferIndex + slice.Length;
        Resize(updatedLength);
        slice.CopyTo(_internalBuffer[_bufferIndex..]);
        _bufferIndex = updatedLength;
    }

    /// <summary>
    /// Appends a newline character to the buffer.
    /// </summary>
    public void AppendLine() => Append(['\n']);

    /// <summary>
    /// Appends the specified characters followed by a newline to the buffer.
    /// </summary>
    /// <param name="input">The characters to append before the newline.</param>
    public void AppendLine(ReadOnlySpan<char> input)
    {
        Append(input);
        AppendLine();
    }

    /// <summary>
    /// Replaces the character at the specified index with the provided character.
    /// </summary>
    /// <param name="index">The zero-based index of the character to replace.</param>
    /// <param name="ch">The new character to set at the specified index.</param>
    /// <exception cref="IndexOutOfRangeException">Thrown when <paramref name="index"/> is greater than or equal to the number of written characters.</exception>
    public void ReplaceAt(int index, char ch)
    {
        if (index >= _bufferIndex)
        {
            throw new IndexOutOfRangeException();
        }

        _internalBuffer[index] = ch;
    }

    /// <summary>
    /// Gets the character at the specified zero-based index from the written buffer.
    /// </summary>
    /// <param name="index">The zero-based index of the requested character.</param>
    /// <returns>The character at the specified index.</returns>
    /// <exception cref="IndexOutOfRangeException">Thrown when <paramref name="index"/> is outside the range of written characters.</exception>
    public char this[int index] =>
        index < _bufferIndex
            ? _internalBuffer[index]
            : throw new IndexOutOfRangeException();

    private void Resize(int updatedSize)
    {
        if (updatedSize <= _internalBuffer.Length)
        {
            return;
        }

        var newBufferLength = _internalBuffer.Length;

        while (updatedSize > newBufferLength)
        {
            newBufferLength *= 2;
        }

        Span<char> newBuffer = new char[newBufferLength];
        _internalBuffer.CopyTo(newBuffer);
        _internalBuffer = newBuffer;
    }

    /// <summary>
    /// Gets a read-only span over the written characters.
    /// </summary>
    /// <returns>A <see cref="ReadOnlySpan{T}"/> over the current contents.</returns>
    public ReadOnlySpan<char> GetSpan() => _internalBuffer[.._bufferIndex];

    /// <summary>
    /// Creates a string from the current written contents.
    /// </summary>
    /// <returns>The concatenated string of the written characters.</returns>
    public override string ToString() => new(GetSpan());
}
