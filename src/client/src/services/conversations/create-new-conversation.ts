import type { EndpointSignature } from "@infrastructure/EndpointSignature";
import { sendRequest } from "@infrastructure/http-client";
import type {
  CreateConversationEndpointRequestModel,
  CreateConversationResponseModel,
} from "@services/conversations/conversation-endpoint-contracts";
import { fetchUserConversations } from "@services/conversations/fetch-user-conversations";
import { conversationLayoutStore } from "@services/messages/conversation-layout-store";

interface CreateConversationEndpointSignature extends EndpointSignature {
  readonly apiRoute: "/conversations";
  readonly method: "POST";
  readonly secure: true;
  readonly request: CreateConversationEndpointRequestModel;
  readonly response: CreateConversationResponseModel;
  readonly searchParams: {
    readonly notify?:
      | "true"
      | "t"
      | "T"
      | "True"
      | "false"
      | "False"
      | "f"
      | "F";
  };
}

export interface CreateConversationArgs extends CreateConversationEndpointRequestModel {
  notify?: boolean;
}
export async function createNewConversation({
  notify,
  ...body
}: CreateConversationArgs) {
  const response = await sendRequest<CreateConversationEndpointSignature>({
    route: "/conversations",
    method: "POST",
    secure: true,
    body,
    searchParams: {
      notify: notify ? "t" : "f",
    },
  });

  if (response.status !== "SUCCESS" || response.statusCode !== 201) {
    return;
  }

  return response.payload;
}

export async function createAndLoadNewConversation(
  args: CreateConversationArgs,
) {
  const { id } = (await createNewConversation(args)) ?? {};

  if (!id) {
    return false;
  }

  conversationLayoutStore.transform((state) => ({
    ...state,
    activeConversationId: id,
  }));
  await fetchUserConversations();

  return true;
}
