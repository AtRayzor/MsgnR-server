import type {ClientFunctionSignatures} from "@infrastructure/connections/signalr-method-signatures";
import {fetchUserConversations} from "@services/conversations/fetch-user-conversations";

export const receiveNewConversation: ClientFunctionSignatures["ReceiveNewConversationNotification"] = async () => {
    await fetchUserConversations();
}