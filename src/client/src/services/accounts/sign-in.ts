import type {NotificationInfo} from "@core/types/notification-info";
import {sendRequest} from "@infrastructure/http-client";
import type {SignInEndpointSignature} from "@services/accounts/account-endpoint-signatures";
import {startUserStateLoaders, userStore,} from "@services/accounts/account-loaders";
import type {SignInEndpointResponseModel} from "@services/accounts/account-models";
import {createStore} from "free-state";

export type SignInFlowStep = "identity" | "password" | "success";

export const signInFlowSteps: string[] = [
  "identity",
  "password",
  "success",
] satisfies SignInFlowStep[];

export interface SignInPageState {
  currentStep?: SignInFlowStep;
  previousStep?: SignInFlowStep;
  email?: string;
  emailFieldError?: string;
  emailError?: string;
  emailAccepted?: boolean;
  password?: string;
  passwordError?: string;
  passwordFieldError?: string;
  passwordAccepted?: string;
  notification?: NotificationInfo;
}

const SIGN_IN_ROUTE_BASE = "/public/auth/sign-in";

export function createSignInRoute(step: SignInFlowStep){
  return `${SIGN_IN_ROUTE_BASE}/${step}`;
}

export const signInPageStore = createStore<SignInPageState>({});

export async function submitSignInEmail() {
  const { email } = signInPageStore.getSnapshot();
  if (!email) return false;

  const respsonse = await sendRequest<SignInEndpointSignature>({
    route: "/signin",
    method: "POST",
    body: { stage: "Identity", email },
    credentials: "include",
  });

  if (respsonse.status === "FAILURE") {
    const proxy = signInPageStore.getProxy();
    proxy.notification = {
      severity: "error",
      title: "Error",
      message: "Something went wrong.",
    };
    return false;
  }

  return true;
}

export async function submitSignInPassword() {
  const { email, password } = signInPageStore.getSnapshot();

  if (!email || !password) return;

  const response = await sendRequest<SignInEndpointSignature>({
    route: "/signin",
    method: "POST",
    body: { stage: "Password", email, password },
    credentials: "include",
  });

  if (response.status !== "FAILURE" && response.statusCode === 200) {
    updateUserState(response.payload);
    startUserStateLoaders();
    signInPageStore.update({});
    return true;
  }

  const proxy = signInPageStore.getProxy();
  proxy.notification = {
    severity: "error",
    title: "Error",
    message: "Something went wrong.",
  };

  return false;
}

function updateUserState({
  accessToken,
  email,
  status: accountStatus,
  emailStatus,
  displayName,
}: SignInEndpointResponseModel) {
  if (!accessToken || !email) {
    throw Error("The user's information could not be updated.");
  }
  const state = {
    isAuthenticated: true,
    accessToken,
  };

  if (
    displayName &&
    accountStatus !== "Created" &&
    (emailStatus === "Modified" || emailStatus == "Verified")
  ) {
    userStore.update({
      ...state,
      info: {
        email,
        displayName,
        accountStatus,
        emailStatus,
      },
    });
    return;
  }

  if (
    accountStatus === "Created" &&
    (emailStatus === "Unverified" || emailStatus == "Verified")
  ) {
    userStore.update({
      ...state,
      info: {
        email,
        accountStatus,
        emailStatus,
      },
    });

    return;
  }

  throw Error("The user's information was not successfully loaded.");
}

export function updateSignInStep(targetStep: string | undefined) {
  if (!signInFlowSteps.includes(targetStep ?? "") && targetStep !== undefined) {
    throw Error("Not found.");
  }

  const state = signInPageStore.getProxy();
  state.previousStep = state.currentStep;
  state.currentStep = targetStep as SignInFlowStep;
}
