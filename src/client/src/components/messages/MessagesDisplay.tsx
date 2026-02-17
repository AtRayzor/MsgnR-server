import {Avatar, List, ListItem, ListItemSlots, Typography,} from "@affine-ui/react/components";
import type {ReceivedMessageDto} from "@core/messages/dtos";
import {useSnapshot} from "@free-state/react";
import {conversationStore} from "@services/conversations/conversation-store";

interface MessageContentProps {
  key: string;
  senderName: string;
  textContent: string;
  sentAt: string;
}

export function MessageContent({
  senderName,
  textContent,
  sentAt,
}: MessageContentProps) {
  return (
    <ListItem>
      <ListItemSlots
        leading={<Avatar identity={senderName} />}
        trailing={sentAt}
      >
        {textContent}
      </ListItemSlots>
    </ListItem>
  );
}

function mapToMessageContentProps({
  messageId,
  senderName,
  sentAt,
  text,
  editedAt,
}: ReceivedMessageDto): MessageContentProps {
  return {
    key: messageId,
    textContent: text,
    senderName: senderName,
    sentAt: sentAt!,
  };
}

export function MessagesDisplay() {
  const state = useSnapshot(conversationStore);

  switch (state.kind) {
    case "identified": {
      if (!state.messages || state.messages.length === 0) {
        return <Typography>No messages were found.</Typography>;
      }

      return (
        <List>
          {state.messages.map(mapToMessageContentProps).map((props) => (
            <MessageContent {...props} />
          ))}
        </List>
      );
    }
    default: {
      return <Typography>No messages to display.</Typography>;
    }
  }
}
