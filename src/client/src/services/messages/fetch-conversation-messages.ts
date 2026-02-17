import { generateOffsetString } from "@core/date-time/generate-offset-string";
import type { ReceivedMessageDto } from "@core/messages/dtos";
import type { EndpointSignature } from "@infrastructure/EndpointSignature";
import { sendRequest } from "@infrastructure/http-client";
import type { MessagesQueryEndpointResponseModel } from "@services/conversations/conversation-endpoint-contracts";
import { conversationStore } from "@services/conversations/conversation-store";

interface MessagesQueryEndpointSignature extends EndpointSignature {
  apiRoute: `/conversations/${string}/messages`;
  method: "GET";
  secure: true;
  response: MessagesQueryEndpointResponseModel[];
}

export async function fetchConversationMessages() {
  const state = conversationStore.getSnapshot();

  if (state.kind !== "identified") {
    throw Error("The conversation state is not loaded.");
  }

  const { conversationId } = state;

  const result = await sendRequest<MessagesQueryEndpointSignature>({
    route: `/conversations/${conversationId}/messages`,
    method: "GET",
    secure: true,
  });

  if (result.status !== "SUCCESS" || result.statusCode !== 200) {
    return false;
  }

  conversationStore.transform((state) => ({
    ...state,
    messages: [
      ...result.payload
        .map(mapToDto)
        .map((dto) => ({ ...dto, conversationId })),
    ],
  }));

  return true;
}

function mapToDto({
  sentAt,
  editAt,
  id: messageId,
  ...rest
}: MessagesQueryEndpointResponseModel): Omit<
  ReceivedMessageDto,
  "conversationId"
> {
  return {
    ...rest,
    messageId,
    sentAt: generateOffsetString(sentAt),
    editedAt: (editAt && generateOffsetString(editAt)) || undefined,
  };
}
