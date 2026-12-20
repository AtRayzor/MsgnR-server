namespace MessageR.Server.Api.Models.Abstract;

public interface ICommandContract<out TPayload>
{
     TPayload Payload { get; }
}