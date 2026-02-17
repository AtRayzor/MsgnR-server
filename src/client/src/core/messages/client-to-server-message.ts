export interface ClientToServerMessage {
    conversationId?: string;
    targetUserId?: string;
    text: string;
    sentAt?: number;
    editedAt?: number;
}

export interface CreateConversationCommandMessage {
    ownerId: string;
    memberIds: string[];
    groupName: string;
}