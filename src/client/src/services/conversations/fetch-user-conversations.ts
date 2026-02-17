import { generateOffsetString } from "@core/date-time/generate-offset-string";
import type { EndpointSignature } from "@infrastructure/EndpointSignature";
import { sendRequest } from "@infrastructure/http-client";
import type {
  UserConversationQueryResponseDto,
  UserConversationLatestMessageDto,
} from "@services/conversations/conversation-dtos";
import type { UserConversationQueryEndpointResponseModel } from "@services/conversations/conversation-endpoint-contracts";
import { conversationLayoutStore } from "@services/messages/conversation-layout-store";

interface UserConversationsQueryEndpointSignature extends EndpointSignature {
  apiRoute: "/conversations";
  method: "GET";
  secure: true;
  response: UserConversationQueryEndpointResponseModel[];
}

export async function fetchUserConversations() {
  const result = await sendRequest<UserConversationsQueryEndpointSignature>({
    route: "/conversations",
    method: "GET",
    secure: true,
  });

  if (result.status !== "SUCCESS" || result.statusCode !== 200) {
    return false;
  }

  conversationLayoutStore.transform((state) => ({
    ...state,
    userConversations: result.payload.map(mapToDto),
  }));

  return true;
}

function mapToDto({
  id,
  groupId,
  groupName,
  latestMessage: latestMessage,
}: UserConversationQueryEndpointResponseModel): UserConversationQueryResponseDto {
  return {
    id,
    groupId,
    groupName,
    latestMessage: mapLatestMessageToDto(latestMessage),
  };
}

function mapLatestMessageToDto(
  contract: UserConversationQueryEndpointResponseModel["latestMessage"],
): UserConversationLatestMessageDto | undefined {
  return (
    contract && {
      id: contract.id,
      text: contract.text,
      senderId: contract.senderId,
      senderName: contract.senderName,
      sentAt: generateOffsetString(contract.sentAt),
      editEdAt: contract.editedAt
        ? generateOffsetString(contract.editedAt)
        : undefined,
    }
  );
}
