#!/usr/bin/env dotnet

#:property TargetFramework=net11.0
#:property LangVersion=preview
#:package System.CommandLine@2.0.12

using System.CommandLine;
using System.Text;

var inputArg = new Argument<string?>("input") { Arity = ArgumentArity.ZeroOrOne };
var fileOption = new Option<string?>("file") { Aliases = { "-f", "--file" }, Required = false };

var rootCommand = new RootCommand { Arguments = { inputArg }, Options = { fileOption } };

var parseResult = rootCommand.Parse(args);

var inputValue = parseResult.GetValue(inputArg);
var filePath = parseResult.GetValue(fileOption);

if (GetInputContent(inputValue, filePath) is not { } inputContent)
{
    return 1;
}

var encoded = Base64Encode(inputContent);
Console.Out.WriteLine(encoded);

return 0;

static string? ReadFile(string path)
{
    if (File.Exists(path))
    {
        return File.ReadAllText(path);
    }

    Console.Error.WriteLine($"File {path} does not exist.");

    return null;
}

static string? GetInputContent(string? inputValue, string? filePath)
{
    switch (inputValue, filePath)
    {
        case (not null, null):
        {
            return inputValue;
        }
        case (null, not null):
        {
            return ReadFile(filePath);
        }
        case (not null, not null):
        {
            Console.Error.WriteLine("An input value and file path cannot both be specified.");

            return null;
        }
        default:
        {
            Console.Error.WriteLine($"No input was specified.");

            return null;
        }
    }
}

static string Base64Encode(ReadOnlySpan<char> chars)
{
    Span<byte> bytes = stackalloc byte[chars.Length];
    Encoding.UTF8.TryGetBytes(chars, bytes, out _);
    var encodedLenght = (bytes.Length + 2) / 3 * 4;
    Span<char> encoded = stackalloc char[encodedLenght];
    Convert.TryToBase64Chars(bytes, encoded, out _);

    return new string(encoded);
}
