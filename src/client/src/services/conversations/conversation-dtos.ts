import type {ConversationQueryEndpointResponseModel} from "@services/conversations/conversation-endpoint-contracts";

export interface UserConversationLatestMessageDto {
        id: string;
        text: string;
        senderId: string;
        senderName: string;
        sentAt: string;
        editEdAt?: string;
}
export interface UserConversationQueryResponseDto {
    id: string;
    groupId: string;
    groupName?: string;
    latestMessage?: UserConversationLatestMessageDto;
}

export type ConversationQueryResponseDto = ConversationQueryEndpointResponseModel;