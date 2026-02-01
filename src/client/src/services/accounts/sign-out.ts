import {sendRequest} from "@infrastructure/http-client";
import type {SignOutEndpointSignature} from "@services/accounts/account-endpoint-signatures";
import {resetUserState, userStore} from "@services/accounts/account-loaders";

export async function handleSignOut() {
  const state = userStore.getProxy();
  if (!state.isAuthenticated) {
    return;
  }

  const response = await sendRequest<SignOutEndpointSignature>({
    route: "/signout",
    method: "POST",
    secure: true,
  });

  if (response.status !== "SUCCESS") {
    return false;
  }

  resetUserState();

  return true;
}
