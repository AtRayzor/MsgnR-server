/*
public record ServerToClientMessage(
    string ConversationId,
    string SenderDisplayName,
    string Text,
    string SentAt
);
 */

export interface ServerToClientMessage {
    conversationId: string;
    messageId: string;
    senderDisplayName: string;
    text: string;
    sentAt: number;
}