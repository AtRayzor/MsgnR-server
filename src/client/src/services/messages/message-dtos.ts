export interface MessagesQueryResponseDto {
    id: string;
    text: string;
    senderName: string;
    sentAt: string;
    editedAt?: string;
}