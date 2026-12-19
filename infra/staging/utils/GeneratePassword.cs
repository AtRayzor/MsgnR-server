#!/usr/bin/env dotnet

#:property TargetFramework=net11.0
#:property LangVersion=preview
#:property ImplicitUsings=enable
#:property Nullable=enable
#:property TreatWarningAsErrors=true
#:package System.CommandLine@2.0.12

using System.CommandLine;
using System.Security.Cryptography;
using System.Text;

var lengthOption = new Option<int>("--length", "-l")
{
    Required = false,
    DefaultValueFactory = _ => 20,
};
var excludedChars = new Option<string?>("--exclude", "-e") { Required = false };
var rootCommand = new RootCommand { Options = { lengthOption } };
var result = rootCommand.Parse(args);
using var generator = RandomNumberGenerator.Create();
var length = result.GetValue(lengthOption) is > 0 and var l
    ? l
    : (int)lengthOption.GetDefaultValue()!;
Span<byte> buffer = stackalloc byte[length];
Span<byte> singleByte = stackalloc byte[1];
generator.GetNonZeroBytes(buffer);
var excluded = GetExcluded(result.GetValue(excludedChars) ?? Defaults.Excluded);

for (var i = 0; i < length; i++)
{
    byte current = 0;

    while (current == 0 || excluded.Contains(current))
    {
        generator.GetBytes(singleByte);
        current = singleByte[0];
    }

    buffer[i] = (byte)(33 + current % 95);
}

Span<char> chars = stackalloc char[length];
Encoding.UTF8.TryGetChars(buffer, chars, out _);

Console.WriteLine(new string(chars));

return;

static Span<byte> GetExcluded(ReadOnlySpan<char> excludedChars)
{
    Span<byte> excludedBytes = new byte[excludedChars.Length * 2];

    return Encoding.UTF8.TryGetBytes(excludedChars, excludedBytes, out var bytesWritten)
        ? excludedBytes[..bytesWritten]
        : [];
}

public static class Defaults
{
    public const string Excluded = "'\":`;= ";
}
