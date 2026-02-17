import {
  type LoadedUserState,
  userStore,
} from "@services/accounts/account-loaders";

export type WaitForUserToLoadReturnModelType =
  | "snapshot"
  | "proxy"
  | "readOnlyProxy";
type WaitForUserToLoadReturnType<
  ModelType extends WaitForUserToLoadReturnModelType,
> = ModelType extends "proxy" ? LoadedUserState : Readonly<LoadedUserState>;
export interface WaitForUserToLoadOptions<
  Return extends WaitForUserToLoadReturnModelType,
> {
  timeout?: number;
  returnType?: Return;
}

export function waitForUserToLoad<
  Return extends WaitForUserToLoadReturnModelType = "snapshot",
>(
  options?: WaitForUserToLoadOptions<Return>,
): Promise<WaitForUserToLoadReturnType<Return>> {
  const { timeout, returnType } = options ?? {};
  const user = userStore.getReadonlyProxy();

  return new Promise<LoadedUserState>((resolve, reject) => {
    let isTimedOut = false;

    const waitForTimeout = () => {
      isTimedOut = true;
    };

    const getReturnValue = () => {
      switch (returnType) {
        case "proxy":
          return userStore.getProxy() as LoadedUserState;
        case "readOnlyProxy":
          return user as Readonly<LoadedUserState>;
        default:
          return userStore.getSnapshot() as Readonly<LoadedUserState>;
      }
    };

    const checkIfUserIsLoaded = () => {
      if (isTimedOut) {
        reject(Error("The user was not loaded within the allotted timespan."));
        return;
      }

      if (user.isLoaded && (!user.isAuthenticated || user.info)) {
        resolve(getReturnValue());
        return;
      }

      setTimeout(checkIfUserIsLoaded, 0);
    };

    if (timeout) {
      setTimeout(waitForTimeout, timeout);
    }

    checkIfUserIsLoaded();
  });
}
