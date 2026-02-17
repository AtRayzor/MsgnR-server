import { IconButton, TextField } from "@affine-ui/react/components";
import "./message-input.scss";
import { SendIcon } from "@components/icons/SendIcon";
import { useTransform } from "@free-state/react";
import { sendMessage } from "@infrastructure/connections/hub-connections";
import { conversationStore } from "@services/conversations/conversation-store";
import type { InputMessageState } from "@services/messages/message-state";
import { type ChangeEventHandler, type SubmitEventHandler } from "react";

export function MessageInput() {
  const [conversationState, conversationStateTransformer] =
    useTransform(conversationStore);

  const onMessageUpdated: ChangeEventHandler<HTMLInputElement> = (e) => {
    const value = e?.target.value;

    conversationStateTransformer((state) => {
      const status =
        state.inputMessage.status !== "empty"
          ? state.inputMessage.status
          : "created";

      switch (state.kind) {
        case "identified": {
          return {
            ...state,
            inputMessage: {
              status,
              target: "conversation",
              conversationId: state.conversationId,
              text: value,
            } satisfies InputMessageState,
          };
        }
        case "user-targeted": {
          return {
            ...state,
            inputMessage: {
              status,
              target: "user",
              text: value,
            },
          };
        }
      }
      return state;
    });
  };

  const handleSubmit: SubmitEventHandler<HTMLFormElement> = async (e) => {
    e?.preventDefault();

    const {
      inputMessage: { text, sentAt, editedAt },
    } = conversationState;

    if (!text) {
      return;
    }

    const conversationId =
      (conversationState.kind === "identified" &&
        conversationState.conversationId) ||
      undefined;
    const targetUserId =
      (conversationState.kind === "user-targeted" &&
        conversationState.inputMessage.targetUserId) ||
      undefined;

    await sendMessage({
      conversationId,
      targetUserId,
      sentAt: sentAt ?? Date.now(),
      text,
      editedAt,
    });
  };

  return (
    <div className="messageInputScope">
      <form onSubmit={handleSubmit}>
        <TextField
          onChange={onMessageUpdated}
          value={conversationState.inputMessage.text}
          variant="outlined"
          trailingIcon={
            <IconButton type="submit" variant="standard">
              <SendIcon />
            </IconButton>
          }
        />
      </form>
    </div>
  );
}
