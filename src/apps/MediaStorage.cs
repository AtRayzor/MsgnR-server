#!/usr/bin/env dotnet

#:sdk Microsoft.NET.Sdk.Web


using Microsoft.AspNetCore.Builder;
using Microsoft.AspNetCore.Mvc;
using Microsoft.Extensions.DependencyInjection;

var builder = WebApplication.CreateBuilder(args);

if(System.Environment.GetEnvironmentVariable("OBJECT_STORAGE_ROOT") is not { } objectStorageRootPath)
{
    throw new InvalidOperationException();
}
// Add services to the container
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddProblemDetails();

var app = builder.Build();

app.MapPut("/upload/{*path}", async (string? path, Stream requestBody, HttpContext context) =>
{

    if(path is null)
    {
        return Results.Problem(statusCode: 404);
    }

    try
    {
        var storagePath = Path.Combine(objectStorageRootPath,  path);
        if(Path.GetDirectoryName(storagePath) is not {} dir)
        {
            return Results.Problem();
        }

        Console.WriteLine(dir);

        if (!Directory.Exists(dir))
        {
            Directory.CreateDirectory(dir);
        }

        var fileStream = new FileStream(storagePath, FileMode.OpenOrCreate, FileAccess.ReadWrite);  
        await requestBody.CopyToAsync(fileStream);
    }
    catch(Exception exc)
    {
        return Results.Problem(statusCode: 500, detail: exc.Message);
    }

    var url = context.Request.Path.Value;

    return Results.Ok(new { Url = url });

});

app.MapDelete("/delete/{*path}", (string? path, HttpContext context) =>
{
      if(path is null)
    {
        return Results.Problem(statusCode: 404);
    }

    var storagePath = Path.Combine(objectStorageRootPath,  path);

    if (!File.Exists(storagePath))
    {
        return Results.Problem(statusCode: 404);
    }

    if(Path.GetDirectoryName(storagePath) is not {} dir)
    {
        return Results.Problem();
    }
    
    try
    {
        File.Delete(storagePath);

        if(Directory.GetFiles(dir) is [])
        {
            Directory.Delete(dir);
        }
    }
    catch
    {
        return Results.Problem(statusCode: 500);
    }

    return Results.NoContent();
});

app.Run();
