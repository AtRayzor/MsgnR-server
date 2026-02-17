import {ConversationMessages} from "@components/messages/ConversationMessages";
import {useSnapshot} from "@free-state/react";
import {conversationStore} from "@services/conversations/conversation-store";
import {Outlet} from "react-router";
import "./conversation-layout.scss";

export function ConversationsLayout() {
  const state = useSnapshot(conversationStore);

  return (
    <div className="conversationLayoutScope">
      <main>
        <div className="layout-container">
          <div className="content-wrapper">
            <Outlet />
          </div>
          <div className="display-wrapper">
            {state.kind !== "empty" && <ConversationMessages />}
          </div>
        </div>
      </main>
    </div>
  );
}
