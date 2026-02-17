import { generateOffsetString } from "@core/date-time/generate-offset-string";
import type { ReceivedMessageDto } from "@core/messages/dtos";
import type { ClientFunctionSignatures } from "@infrastructure/connections/signalr-method-signatures";
import { conversationStore } from "@services/conversations/conversation-store";

export const receiveMessage: ClientFunctionSignatures["ReceiveMessageAsync"] =
  async ({
    senderDisplayName: senderName,
    text,
    conversationId,
    sentAt,
    messageId,
  }) => {
    conversationStore.transform((state) => {
      if (state.kind !== "identified") {
        return state;
      }

      const messageDto: ReceivedMessageDto = {
        messageId,
        senderName,
        text,
        conversationId,
        sentAt: generateOffsetString(sentAt),
      };

      return {
        ...state,
        messages: [...(state.messages ?? []), messageDto],
      };
    });
  };
