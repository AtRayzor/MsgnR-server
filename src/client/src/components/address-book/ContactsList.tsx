import {
  Avatar,
  IconButton,
  List,
  ListItem,
  ListItemContent,
  ListItemSlots,
  Typography,
} from "@affine-ui/react/components";
import {ChatIcon} from "@components/icons/ChatIcon";
import {useSnapshot} from "@free-state/react";
import {userStore} from "@services/accounts/account-loaders";
import {addressBookStore} from "@services/address-book/address-book-store";

export function ContactsList() {
  const state = useSnapshot(addressBookStore);
  const user = useSnapshot(userStore);

  const handleChatIconClicked = async (contactId: string) => {
  };

  if (!state.isLoaded) {
    return null;
  }

  if (!state.contacts || state.contacts.length < 1) {
    return <Typography>No contacts found.</Typography>;
  }

  return (
    <List>
      {state.contacts.map((contact) => (
        <ListItem>
          <ListItemSlots
            leading={<Avatar identity={contact.name} />}
            trailing={
              <IconButton onClick={() => handleChatIconClicked(contact.id)}>
                <ChatIcon />
              </IconButton>
            }
          >
            <ListItemContent label={contact.name}>
              {contact.email}
            </ListItemContent>
          </ListItemSlots>
        </ListItem>
      ))}
    </List>
  );
}
