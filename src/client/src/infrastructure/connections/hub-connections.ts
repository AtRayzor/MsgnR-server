import type {
  ClientFunctionSignatures,
  HubMethodSignatures,
} from "@infrastructure/connections/signalr-method-signatures";
import {HttpTransportType, type HubConnection, HubConnectionBuilder, LogLevel,} from "@microsoft/signalr";

let hubConnection: HubConnection | null = null;

export async function connectToHub(
  accessTokenFactory: () => string | Promise<string>,
) {
  try {
    hubConnection ??= new HubConnectionBuilder()
      .withUrl(appConfig.serverHubUrl, {
        transport: HttpTransportType.WebSockets,
        skipNegotiation: true,
        accessTokenFactory: accessTokenFactory,
      })
      .configureLogging(LogLevel.Trace)
      .withAutomaticReconnect()
      .build();

    if (hubConnection.state === "Connected") {
      return;
    }

    await hubConnection.start();
  } catch (e) {
    console.error(e);
    throw e;
  }
}

export async function attachToGroup(groupId: string) {
  const attachMethod: keyof HubMethodSignatures = "AttachAsync";
  await hubConnection?.invoke(attachMethod, groupId);
}

export async function detachFromGroup(groupId: string) {
  const detachMethod: keyof HubMethodSignatures = "DetacheAsync";
  await hubConnection?.invoke(detachMethod, groupId);
}

export async function disconnectFromHub() {
  await hubConnection?.stop();
}

export const sendMessage: HubMethodSignatures["SendMessageAsync"] = async (
  message,
) => {
  const sendMessageMethod: keyof HubMethodSignatures = "SendMessageAsync";
  await hubConnection!.invoke(sendMessageMethod, message);
};

export type ReceivableHubMessageType = "conversation-message" | "new-conversation" | "confirm-attached-to-group";

interface MessageTypeToMethodMap {
  "conversation-message": "ReceiveMessageAsync";
  "new-conversation": "ReceiveNewConversationNotification";
  "confirm-attached-to-group": "ConfirmAttachedToGroup";
}

const messageTypeToMethodMap :MessageTypeToMethodMap = {
  "conversation-message": "ReceiveMessageAsync",
  "new-conversation": "ReceiveNewConversationNotification",
  "confirm-attached-to-group": "ConfirmAttachedToGroup",
}

export function initializeHubListener<MessageType extends ReceivableHubMessageType>(messageType: MessageType, onReceived: ClientFunctionSignatures[MessageTypeToMethodMap[MessageType]]){
  hubConnection?.on(messageTypeToMethodMap[messageType], onReceived);
}

export async function initializeConversationConnection(
  groupId: string,
  callback: ClientFunctionSignatures["ReceiveMessageAsync"],
  accessTokenFactory: () => string | Promise<string>,
) {
  await connectToHub(accessTokenFactory);
  await attachToGroup(groupId);
  initializeHubListener("conversation-message", callback);
}
