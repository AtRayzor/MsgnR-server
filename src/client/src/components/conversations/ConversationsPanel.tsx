import {
  Avatar,
  Button,
  Column,
  IconButton,
  List,
  ListItem,
  ListItemContent,
  ListItemSlots,
  Row,
  TextField,
  Typography,
} from "@affine-ui/react/components";
import { ContactsList } from "@components/address-book/ContactsList";
import { UserConversationsList } from "@components/conversations/UserConversationsList";
import { ChatIcon } from "@components/icons/ChatIcon";
import { useSnapshot, useTransform } from "@free-state/react";
import { getAuthenticatedUser } from "@services/accounts/get-authenticated-user";
import { addressBookStore } from "@services/address-book/address-book-store";
import type { CreateConversationEndpointRequestModel } from "@services/conversations/conversation-endpoint-contracts";
import { createStore } from "free-state";
import type { ChangeEventHandler } from "react";
import { useNavigate } from "react-router";

export function ConversationsPanel() {
  const navigate = useNavigate();
  const handleNewChatClick = async () => {
    navigate("/app/chat/active/new");
  };

  return (
    <Column gap={24}>
      <Row>
        <Button onClick={handleNewChatClick}>New Chat</Button>
      </Row>
      <UserConversationsList />
    </Column>
  );
}

type NewConversationState = Partial<CreateConversationEndpointRequestModel>;

const newConversationStore = createStore<NewConversationState>({});

function NewConversation() {
  const addressBookState = useSnapshot(addressBookStore);
  const [state, stateTransformer] = useTransform(newConversationStore);

  if (!addressBookState.isLoaded) {
    return null;
  }

  const handleItemSelected = async (id: string) => {
      const user = await getAuthenticatedUser();

      stateTransformer((state) => ({
          ...state,
          initialMemberIds:[id,]
      }));
  };

  const handleGroupNameChanged: ChangeEventHandler<HTMLInputElement> = (e) => {
    const value = e.target?.value;
    stateTransformer((state) => ({
      ...state,
      groupName: value,
    }));
  };

  const handleSubmit = async () => {
    const user = await getAuthenticatedUser();


  };

  return (
    <Column gap={24}>
      <Typography variant="display">New Chat</Typography>
      <TextField />
      <List onItemClicked={h}>
        return (
        <List>
          {addressBookState.contacts?.map((contact) => (
            <ListItem key={contact.id}>
              <ListItemSlots leading={<Avatar identity={contact.name} />}>
                <ListItemContent label={contact.name}>
                  {contact.email}
                </ListItemContent>
              </ListItemSlots>
            </ListItem>
          ))}
        </List>
        );
      </List>
    </Column>
  );
}
