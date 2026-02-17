import { sendRequest } from "@infrastructure/http-client";
import type {
  FetchUserInfoEndpointSignature,
  RefreshTokensEndpointSignature,
} from "@services/accounts/account-endpoint-signatures";
import {
  type AccountStatus,
  EmailStatus,
} from "@services/accounts/account-models";
import { createStore } from "free-state";

let refreshTokensIntervalId: number | null = null;
let userInfoIntervalId: number | null = null;

interface UserInfoBase {
  displayName?: string;
  email: string;
  accountStatus: AccountStatus;
  emailStatus: EmailStatus;
}

export interface NewUserInfo extends UserInfoBase {
  displayName?: undefined;
  accountStatus: AccountStatus.CREATED;
  emailStatus: EmailStatus.UNVERIFIED | EmailStatus.VERIFIED;
}

export interface ActivatedUserInfo extends UserInfoBase {
  displayName: string;
  resourceId: string;
  accountStatus: AccountStatus.ACTIVE | AccountStatus.SUSPENDED;
  emailStatus: EmailStatus.VERIFIED | EmailStatus.MODIFIED;
}

export type UserInfo = NewUserInfo | ActivatedUserInfo;

export interface UnloadedUserState {
  isAuthenticated?: undefined;
  isLoaded: boolean;
}

export interface AuthenticatedUserState {
  isLoaded: true;
  isAuthenticated: true;
  info?: UserInfo;
  accessToken: string;
}

interface UnauthenticatedUserState {
  isLoaded: true;
  isAuthenticated: false;
}

export type LoadedUserState = UnauthenticatedUserState | AuthenticatedUserState;

export type UserState = UnloadedUserState | LoadedUserState;
export const userStore = createStore<UserState>({ isLoaded: false });

async function fetchUserInfo() {
  const user = userStore.getProxy();
  if (!user.isLoaded || !user.isAuthenticated) {
    return;
  }

  const response = await sendRequest<FetchUserInfoEndpointSignature>({
    route: "/accounts/info",
    method: "GET",
    secure: true,
  });

  if (response.status === "FAILURE") {
    if (response.source === "CLIENT") {
      console.error(response.message);
      return;
    }

    console.error(response.problem.detail);
    return;
  }

  if (response.statusCode !== 200) {
    throw Error("Invalid status code returned.");
  }

  const {
    displayName,
    accountId: _,
    resourceId,
    email,
    accountStatus,
    emailStatus,
  } = response.payload;

  if (
    displayName &&
    accountStatus !== "Created" &&
    (emailStatus === "Modified" || emailStatus == "Verified")
  ) {
    user.info = {
      email,
      accountStatus,
      emailStatus,
      resourceId,
      displayName,
    };

    return;
  }

  if (
    accountStatus === "Created" &&
    (emailStatus === "Unverified" || emailStatus == "Verified")
  ) {
    user.info = {
      email,
      accountStatus,
      emailStatus,
    };

    return;
  }

  throw Error("The user's information was not successfully loaded.");
}

async function refreshTokens() {
  const response = await sendRequest<RefreshTokensEndpointSignature>({
    route: `accounts/tokens`,
    method: "POST",
    credentials: "include",
  });

  if (response.status === "FAILURE") {
    userStore.transform(() => ({ isLoaded: true, isAuthenticated: false }));
    return;
  }

  if (response.statusCode !== 200) {
    throw Error("The server returned an unexpected status code.");
  }

  userStore.update({
    isLoaded: true,
    isAuthenticated: true,
    accessToken: response.payload.accessToken,
  });
}

export function startUserStateLoaders() {
  refreshTokensIntervalId = setInterval(refreshTokens, 870000); // 870,000 ms = 14.5 min
  userInfoIntervalId = setInterval(fetchUserInfo, 150000); // 1,500,000 ms = 25 min
}

export function resetUserState() {
  if (refreshTokensIntervalId) {
    clearInterval(refreshTokensIntervalId);
  }

  if (userInfoIntervalId) {
    clearInterval(userInfoIntervalId);
  }

  userStore.transform(() => ({ isLoaded: true, isAuthenticated: false }));
  refreshTokensIntervalId = null;
  userInfoIntervalId = null;
}

export async function bootstrapUserState() {
  const state = userStore.getReadonlyProxy();
  await refreshTokens();

  if (!state.isAuthenticated) {
    return;
  }

  await fetchUserInfo();
  startUserStateLoaders();
}
