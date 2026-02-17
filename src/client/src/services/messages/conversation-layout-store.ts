import type { UserConversationQueryResponseDto } from "@services/conversations/conversation-dtos";
import { createStore } from "free-state";

export type ConversationLayoutActivePage =
  | "contacts"
  | "conversations"
  | "none";

export type ConversationLayoutParams =
  | { targetUserId: string; conversationId?: undefined }
  | { targetUserId?: undefined; conversationId: string };
export interface ConversationsLayoutState {
  redirectRequired?: boolean;
  activePage: ConversationLayoutActivePage;
  action?: string;
  params?: ConversationLayoutParams;
  userConversations?: UserConversationQueryResponseDto[];
}

export const conversationLayoutStore = createStore<ConversationsLayoutState>({
  activePage: "none",
});
