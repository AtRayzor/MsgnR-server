#!/usr/bin/env dotnet

#:project ../../src/server/src/Core/MessageR.Server.Core.csproj

using MessageR.Server.Core.Utils;

if (args is not [{ IsEmptyOrWhiteSpace: false } input])
{
    Console.Error.WriteLine("Empty input is invalid.");
    return 1;
}

try
{
    Console.WriteLine(Base64Encoding.Base64Decode(input));
}
catch (Exception)
{
    Console.Error.WriteLine($"The input '{input}' could not be decoded to a GUID.");
    return 1;
}

return 0;
