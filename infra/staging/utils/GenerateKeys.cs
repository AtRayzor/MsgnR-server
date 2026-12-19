#!/usr/bin/env dotnet

#:property TargetFramework=net11.0
#:property LangVersion=preview
#:property ImplicitUsings=enable
#:property Nullable=enable
#:property TreatWarningAsErrors=true
#:package System.CommandLine@2.0.12

using System.CommandLine;
using System.Security.Cryptography;

var lengthOption = new Option<int>("--length", "-l")
{
    Description = "The length of the key.",
    DefaultValueFactory = _ => 400,
};

var rootCommand = new RootCommand { Options = { lengthOption } };
var parseResult = rootCommand.Parse(args);
var length = parseResult.GetValue(lengthOption);

using var generator = RandomNumberGenerator.Create();

Span<byte> buffer = stackalloc byte[length];
generator.GetBytes(buffer);

var encodedLength = (buffer.Length + 2) / 3 * 4;
Span<char> encoded = stackalloc char[encodedLength];
Convert.TryToBase64Chars(buffer, encoded, out _);

Console.WriteLine(new string(encoded.TrimEnd('=')));
