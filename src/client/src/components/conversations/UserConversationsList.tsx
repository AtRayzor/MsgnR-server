import {
  Avatar,
  List,
  ListItem,
  ListItemContent,
  ListItemSlots,
  Typography,
} from "@affine-ui/react/components";
import { useSnapshot } from "@free-state/react";
import { conversationLayoutStore } from "@services/messages/conversation-layout-store";
import { useState } from "react";
import { useLocation, useNavigate } from "react-router";

export function UserConversationsList() {
  const { userConversations } = useSnapshot(conversationLayoutStore);
  const [selectedId, setSelectedId] = useState<string | undefined>();
  const navigate = useNavigate();
  const { pathname } = useLocation();

  if (!userConversations?.length) {
    return <Typography>No conversations found.</Typography>;
  }

  const handleItemClicked = (itemId: string) => {
    setSelectedId(itemId);
    navigate(`${pathname}?c=${itemId}`);
  };

  return (
    <List onItemClicked={handleItemClicked}>
      {userConversations.map((conversation) => (
        <ListItem
          key={conversation.id}
          itemId={conversation.id}
          onClick={() => handleItemClicked(conversation.id)}
          selected={selectedId === conversation.id}
        >
          <ListItemSlots
            leading={
              conversation.latestMessage && (
                <Avatar identity={conversation.latestMessage.senderName} />
              )
            }
            trailing={
              conversation.latestMessage?.sentAt && (
                <Typography>{conversation.latestMessage?.sentAt}</Typography>
              )
            }
          >
            <ListItemContent title={conversation.groupName}>
              {conversation.latestMessage?.text}
            </ListItemContent>
          </ListItemSlots>
        </ListItem>
      ))}
    </List>
  );
}
