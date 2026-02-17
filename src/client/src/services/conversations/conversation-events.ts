import { shallowEquals } from "@core/utils/shallow-equals";
import { conversationStore } from "@services/conversations/conversation-store";
import { conversationLayoutStore } from "@services/messages/conversation-layout-store";

export const setTargetedUserIdEvent = conversationLayoutStore.createEvent(
  (state, previousState) =>
    Boolean(
      state.params?.targetUserId &&
      previousState?.params?.targetUserId !== state.params.targetUserId,
    ),
);

export const setConversationIdEvent = conversationLayoutStore.createEvent(
  (state, previousState) =>
    Boolean(
      state.params?.conversationId &&
      previousState?.params?.conversationId !== state.params.conversationId,
    ),
);

export const conversationLoadedEvent = conversationStore.createEvent(
  (state, previousState) =>
    previousState?.kind !== "identified" && state.kind === "identified",
);

export const conversationUnloadedEvent = conversationStore.createEvent(
  (state, previousState) =>
    previousState?.kind === "identified" && state.kind !== "identified",
);

export const userTargetedEvent = conversationStore.createEvent(
  (state, previousState) =>
    previousState?.kind !== "user-targeted" && state.kind === "user-targeted",
);

export const actionChangeEvent = conversationLayoutStore.createEvent(
  (state, previousState) => Boolean(state.action !== previousState?.action),
);

export const inputMessageChangeEvent = conversationStore.createEvent(
  (state, previousState) =>
    !shallowEquals(state.inputMessage, previousState?.inputMessage),
);

export const activeConversationsLoadedEvent =
  conversationLayoutStore.createEvent(
    (state, previousState) =>
      state.activePage === "conversations" && previousState !== state,
  );

export const contactsPageLoadedEvent = conversationLayoutStore.createEvent(
  (state, previousState) =>
    state.activePage === "conversations" && previousState !== state,
);
