export interface CreateConversationEndpointRequestModel {
    ownerId: string;
    initialMemberIds: string[];
    groupName?: string;
}

export interface CreateConversationResponseModel {
    id: string;
    groupId: string;
}

export interface ConversationQueryEndpointResponseModel {
    id: string;
    groupId: string;
    ownerId: string;
    groupName: string;
    groupMemberIds: string[];
    messageCount: number;
}

export interface MessagesQueryEndpointResponseModel {
    id: string;
    text: string;
    senderId: string;
    senderName: string;
    sentAt: number;
    editAt?: number;
}

export interface UserConversationQueryEndpointResponseModel {
    id: string;
    groupId: string;
    groupName?: string;
    latestMessage?: {
        id: string;
        text: string;
        senderId: string;
        senderName: string;
        sentAt: number;
        editedAt?: number;
    }
}
