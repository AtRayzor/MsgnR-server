import type {ServerToClientMessage} from "@core/messages/server-to-client-message";

export interface ReceivedMessageDto {
    messageId: string;
    conversationId: string;
    senderName: string;
    text: string;
    sentAt?: string;
    editedAt?: string;
}

export type SentMessageDto = ServerToClientMessage;