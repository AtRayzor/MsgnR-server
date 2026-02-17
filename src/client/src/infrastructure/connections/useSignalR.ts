import type {
  ClientFunctionSignatures,
  HubMethodSignatures,
} from "@infrastructure/connections/signalr-method-signatures";
import {
  HttpTransportType,
  HubConnection,
  HubConnectionBuilder,
} from "@microsoft/signalr";
import { useEffect } from "react";

export interface ServerCallableClientCallbacks {
  receiveMessage: ClientFunctionSignatures["ReceiveMessageAsync"];
}

export interface ClientCallableServerMethods {
  sendMessage: HubMethodSignatures["SendMethodAsync"];
}

let hubConnection: HubConnection | null = null;

let receiveMessageHandlers: Set<
  ClientFunctionSignatures["ReceiveMessageAsync"]
> | null = null;

export function useSignalR(
  callbacks?: ServerCallableClientCallbacks,
): ClientCallableServerMethods {
  useEffect(() => {
    const receiveMessage = callbacks?.receiveMessage;

    if (receiveMessage) {
      receiveMessageHandlers ??= new Set();
      receiveMessageHandlers?.add(receiveMessage);
    }
  }, [callbacks?.receiveMessage]);

  useEffect(() => {
    const { receiveMessage } = callbacks ?? {};

    const cleanup = () => {
      if (hubConnection && hubConnection.state === "Connected") {
        hubConnection?.stop();
      }

      if (receiveMessage) {
        receiveMessageHandlers?.delete(receiveMessage);
      }
    };

    if (hubConnection && hubConnection.state !== "Disconnected") {
      return cleanup;
    }

    hubConnection = new HubConnectionBuilder()
      .withUrl(appConfig.serverHubUrl, {
        transport: HttpTransportType.WebSockets,
        skipNegotiation: true,
      })
      .withAutomaticReconnect()
      .build();
    hubConnection.start().then();

    const receiveMessageHandler: ClientFunctionSignatures["ReceiveMessageAsync"] =
      async (message) => {
        receiveMessageHandlers ??= new Set();
        const promises = [...receiveMessageHandlers].map((handler) =>
          handler(message),
        );

        await Promise.all(promises);
      };

    const receiveMethodName: keyof ClientFunctionSignatures =
      "ReceiveMessageAsync";
    hubConnection.on(receiveMethodName, receiveMessageHandler);

    return cleanup;
  }, [callbacks]);

  const sendMessage: HubMethodSignatures["SendMessageAsync"] = async (
    message,
  ) => {
    const sendMessageMethodName: keyof HubMethodSignatures = "SendMessageAsync";
    hubConnection?.invoke(sendMessageMethodName, JSON.stringify(message));
  };

  return {
    sendMessage,
  };
}
