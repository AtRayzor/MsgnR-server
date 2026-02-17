import { router } from "@app/Router";
import {
  detachFromGroup,
  initializeConversationConnection,
} from "@infrastructure/connections/hub-connections";
import { userStore } from "@services/accounts/account-loaders";
import { getAuthenticatedUser } from "@services/accounts/get-authenticated-user";
import { waitForUserToLoad } from "@services/accounts/wait-for-user-to-load";
import {
  loadAddressBookEvent,
  unloadAddressBookEvent,
} from "@services/address-book/address-book-events";
import { addressBookStore } from "@services/address-book/address-book-store";
import { fetchContacts } from "@services/address-book/fetch-contacts";
import {
  actionChangeEvent,
  conversationLoadedEvent,
  conversationUnloadedEvent,
  setConversationIdEvent,
  setTargetedUserIdEvent,
} from "@services/conversations/conversation-events";
import { conversationStore } from "@services/conversations/conversation-store";
import { fetchConversation } from "@services/conversations/fetch-conversation";
import { fetchUserConversations } from "@services/conversations/fetch-user-conversations";
import {
  conversationLayoutStore,
  type ConversationsLayoutState,
} from "@services/messages/conversation-layout-store";
import { fetchConversationMessages } from "@services/messages/fetch-conversation-messages";
import { receiveMessage } from "@services/messages/receive-message";
import { type LoaderFunctionArgs } from "react-router";

export async function conversationsLayoutLoader({
  request: { url },
  params: { "*": action },
}: LoaderFunctionArgs) {
  const urlObj = new URL(url);
  const conversationParam = urlObj.searchParams.get("c");
  const targetedUserParam = urlObj.searchParams.get("t");

  await waitForUserToLoad();

  if (conversationParam && targetedUserParam) {
    throw Error();
  }

  conversationLayoutStore.transform((state) => {
    if (
      (state.params?.conversationId && !conversationParam) ||
      (state.params?.targetUserId && !targetedUserParam)
    ) {
      return {
        ...state,
        redirectRequired: true,
      };
    }

    if (conversationParam) {
      if (state.params?.conversationId == conversationParam) {
        return state;
      }

      return {
        ...state,
        params: { conversationId: conversationParam },
        redirectRequired: false,
      };
    }

    if (targetedUserParam) {
      if (state.params?.targetUserId === targetedUserParam) {
        return state;
      }

      return {
        ...state,
        redirectRequired: false,
        params: {
          targetUserId: targetedUserParam,
        },
      } satisfies ConversationsLayoutState;
    }

    return state;
  });

  conversationLayoutStore.transform((state) => {
    return { ...state, action };
  });

  const layoutState = conversationLayoutStore.getSnapshot();

  if (layoutState.params?.conversationId) {
    await fetchConversation();
  }
}

export async function userConversationsPageLoader() {
  const user = await getAuthenticatedUser();

  conversationLayoutStore.transform((state) => ({
    ...state,
    activePage: "conversations",
  }));

  await fetchUserConversations();

  const conversationState = conversationStore.getSnapshot();

  if (conversationState.kind !== "identified") {
    return;
  }

  await initializeConversationConnection(
    conversationState.groupId,
    receiveMessage,
    () => {
      return user.accessToken;
    },
  );
}

export async function contactsPageLoader() {
  await waitForUserToLoad();

  conversationLayoutStore.transform((state) => ({
    ...state,
    activePage: "contacts",
  }));

  await fetchContacts();
}

setTargetedUserIdEvent.attach(async (state) => {
  if (!state.redirectRequired) {
    return;
  }

  await router.navigate(`/app/chats/active?t=${state.params?.targetUserId}`);
});

setConversationIdEvent.attach(async (state) => {
  if (!state.redirectRequired) {
    return;
  }

  await router.navigate(`/app/chats/active?c=${state.params?.conversationId}`);
});

loadAddressBookEvent.attach(async () => {
  await fetchContacts();
});

unloadAddressBookEvent.attach(() => {
  addressBookStore.update({ isLoaded: false });
});

conversationLoadedEvent.attach(async (state) => {
  if (state.kind !== "identified") {
    return;
  }

  await fetchConversationMessages();

  const accessTokenFactory = () => {
    const user = userStore.getSnapshot();

    if (!user.isLoaded || !user.isAuthenticated) {
      throw Error("The user is not authenticated.");
    }

    return user.accessToken;
  };

  await initializeConversationConnection(
    state.groupId,
    receiveMessage,
    accessTokenFactory,
  );
});

conversationUnloadedEvent.attach(async (state) => {
  if (state.kind !== "identified") {
    return;
  }

  await detachFromGroup(state.groupId);
});

actionChangeEvent.attach(async (state) => {
  if (state.action !== "new") {
    return;
  }

  await fetchContacts();
});
