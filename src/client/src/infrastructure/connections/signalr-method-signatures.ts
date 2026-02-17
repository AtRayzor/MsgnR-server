import type {
    ServerToClientMessage
} from "@core/messages/server-to-client-message.ts";
import type {
    ClientToServerMessage, CreateConversationCommandMessage
} from "@core/messages/client-to-server-message.ts";
import type {
    NewConversationNotification
} from "@core/messages/new-conversation-notification.ts";

// Client side functions



export interface ClientFunctionSignatures {
    "ReceiveMessageAsync": (message: ServerToClientMessage) => Promise<void>;
    "ConfirmAttachedToGroup": (groupId: string) => Promise<void>;
    "ReceiveNewConversationNotification": (notification: NewConversationNotification) => Promise<void>;
}

export interface HubMethodSignatures {
   "SendMessageAsync": (message: ClientToServerMessage) => Promise<void>;
   "AttachAsync": (groupId: string) => Promise<void>;
   "DetacheAsync": (groupId: string) => Promise<void>;
   "AddNewConversationAsync": (command: CreateConversationCommandMessage) => Promise<void>;
}

export type ClientFunctionNames = keyof ClientFunctionSignatures;
export type HubMethodNames = keyof HubMethodSignatures;