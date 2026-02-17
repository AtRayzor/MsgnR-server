import type { ReceivedMessageDto } from "@core/messages/dtos";
import type {
  ConversationInputMessageState,
  EmptyInputMessageState,
  TargetedInputMessageState,
} from "@services/messages/message-state";
import { createStore } from "free-state";

export type ConversationKind = "identified" | "user-targeted" | "empty";

interface ConversationStateBase {
  kind: ConversationKind;
  inputMessage:
    | TargetedInputMessageState
    | ConversationInputMessageState
    | EmptyInputMessageState;
}

interface EmptyConversationState extends ConversationStateBase {
  kind: "empty";
  inputMessage: EmptyInputMessageState;
}

interface IdentifiedConversationState extends ConversationStateBase {
  kind: "identified";
  conversationId: string;
  groupId: string;
  groupName?: string;
  messages?: ReceivedMessageDto[];
  inputMessage: ConversationInputMessageState | EmptyInputMessageState;
}

interface UserTargetedConversationState extends ConversationStateBase {
  kind: "user-targeted";
  inputMessage: TargetedInputMessageState;
}

export type ConversationState =
  | EmptyConversationState
  | IdentifiedConversationState
  | UserTargetedConversationState;
export const conversationStore = createStore<ConversationState>({
  kind: "empty",
  inputMessage: { status: "empty", target: "none" },
});
