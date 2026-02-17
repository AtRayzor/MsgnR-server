import {conversationLayoutStore} from "@services/messages/conversation-layout-store";

export const loadAddressBookEvent = conversationLayoutStore.createEvent(
  (state, previousState) =>
    Boolean(
      state.panel2ContentId === "address-book" &&
      state.panel2ContentId !== previousState?.panel2ContentId,
    ),
);

export const unloadAddressBookEvent = conversationLayoutStore.createEvent(
  (state, previousState) =>
    Boolean(
      state.panel2ContentId !== "address-book" &&
      state.panel2ContentId !== previousState?.panel2ContentId,
    ),
);
