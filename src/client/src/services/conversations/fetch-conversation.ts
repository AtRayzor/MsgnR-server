import type { EndpointSignature } from "@infrastructure/EndpointSignature";
import { sendRequest } from "@infrastructure/http-client";
import type { ConversationQueryEndpointResponseModel } from "@services/conversations/conversation-endpoint-contracts";
import { conversationStore } from "@services/conversations/conversation-store";
import { conversationLayoutStore } from "@services/messages/conversation-layout-store";

interface ConversationQueryEndpointSignature extends EndpointSignature {
  apiRoute: `/conversations/${string}`;
  method: "GET";
  response: ConversationQueryEndpointResponseModel;
  secure: true;
}

export async function fetchConversation() {
  const { conversationId } = conversationLayoutStore.getSnapshot().params ?? {};

  if (!conversationId) {
    return false;
  }

  const result = await sendRequest<ConversationQueryEndpointSignature>({
    route: `/conversations/${conversationId}`,
    method: "GET",
    secure: true,
  });

  if (result.status !== "SUCCESS" || result.statusCode !== 200) {
    return false;
  }

  conversationStore.update({
    kind: "identified",
    conversationId: result.payload.id,
    groupId: result.payload.groupId,
    inputMessage: { status: "empty", target: "none" },
  });

  return true;
}
