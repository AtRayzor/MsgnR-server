import type { AuthenticatedUserState } from "@services/accounts/account-loaders";
import {
  waitForUserToLoad,
  type WaitForUserToLoadReturnModelType,
} from "@services/accounts/wait-for-user-to-load";

export async function getAuthenticatedUser(
  returnType: WaitForUserToLoadReturnModelType = "snapshot",
) {
  const user = await waitForUserToLoad({ returnType });

  if (!user.isAuthenticated) {
    throw Error("The requested user is not authenticated.");
  }

  return user as AuthenticatedUserState;
}
