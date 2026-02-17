import { router } from "@app/Router";
import { initializeHubListener } from "@infrastructure/connections/hub-connections";
import {
  userProfileLoadedEvent,
  userUnauthenticatedEvent,
} from "@services/accounts/account-events";
import type { AuthenticatedUserState } from "@services/accounts/account-loaders";
import { getAuthenticatedUser } from "@services/accounts/get-authenticated-user";
import { receiveNewConversation } from "@services/conversations/receive-new-conversation";
import { type LoaderFunctionArgs, redirect } from "react-router";

export async function appRouteLoader({ request: { url } }: LoaderFunctionArgs) {
  await getAuthenticatedUser("snapshot");
  const pathname = new URL(url).pathname;

  if (pathname === "/app") {
    throw redirect("/app/chats/active");
  }

  initializeHubListener("new-conversation", receiveNewConversation);
}

userProfileLoadedEvent.attach(async (user) => {
  const authenticated = user as AuthenticatedUserState;

  if (location.pathname.startsWith("/public/auth/sign-in")) {
    return;
  }

  switch (authenticated.info?.accountStatus) {
    case "Created":
      {
        if (location.pathname.startsWith("/account/profile")) {
          return;
        }

        await router.navigate("/account/profile/new/info");
      }
      break;
    case "Suspended":
      throw Error("The current user is suspends");
    case "Active":
      {
        if (location.pathname.startsWith("/app")) {
          break;
        }

        await router.navigate("/app");
      }
      break;
  }
});

userUnauthenticatedEvent.attach(async () => {
  const pathname = router.state.location.pathname;

  if (pathname === "/" || pathname.startsWith("/public")) {
    return;
  }

  await router.navigate("/");
});
