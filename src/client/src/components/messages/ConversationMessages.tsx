import {Column} from "@affine-ui/react/components";
import {MessageInput} from "@components/messages/MessageInput";
import {MessagesDisplay} from "@components/messages/MessagesDisplay";

export function ConversationMessages() {
  return (
    <div className="message-display-wrapper">
      <Column className="message-display">
        <MessagesDisplay />
        <MessageInput />
      </Column>
    </div>
  );
}
