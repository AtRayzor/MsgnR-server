namespace MessageR.Server.Core.Utils;

public static class ReceiverUtils
{
    extension<T>(T value)
    {
        public T Also(Action<T> action)
        {
            action(value);

            return value;
        }

        public async Task<T> AlsoAsync(Func<T, ValueTask> action)
        {
            await action(value);

            return value;
        }
    }

    extension<T, R>(T value)
    {
        public R Let(Func<T, R> func) => func(value);

        public Task<R> LetAsync(Func<T, Task<R>> callback) => callback(value);
    }
}
