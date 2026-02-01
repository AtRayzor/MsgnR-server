import type { NotificationInfo } from "@core/types/notification-info";
import { sendRequest } from "@infrastructure/http-client";
import type { RegistrationEndpointSignature } from "@services/accounts/account-endpoint-signatures";
import { createStore } from "free-state";

export type RegistrationPageStep =
  | "identity"
  | "password"
  | "verification"
  | "complete";

export interface PasswordFieldValidationState {
  hasUppercase?: boolean;
  hasLowercase?: boolean;
  hasDigit?: boolean;
  hasSpecial?: boolean;
  hasValidLength?: boolean;
  hasInvalidChars?: boolean;
  passwordsMatch?: boolean;
}

export interface RegistrationPageState {
  step?: RegistrationPageStep;
  email?: string;
  emailFieldError?: string;
  identityStepComplete?: boolean;
  password?: string;
  passwordFieldValidation?: PasswordFieldValidationState;
  repeatPassword?: string;
  repeatPasswordFieldError?: string;
  passwordStepComplete?: boolean;
  notification?: NotificationInfo;
}

export const registrationPageStore = createStore<RegistrationPageState>({});

export async function submitEmail() {
  const state = registrationPageStore.getProxy();
  if (!state.email) {
    return false;
  }

  try {
    const response = await sendRequest<RegistrationEndpointSignature>({
      route: "/registration",
      method: "POST",
      body: { stage: "Identity", email: state.email },
      credentials: "include",
    });

    if (response.status === "SUCCESS") {
      return true;
    }

    state.notification = {
      title: "Error",
      severity: "error",
      message: "Something went wrong.",
    };

    return false;
  } catch (e) {
    if (e instanceof Error) console.error(e.message);
    state.notification = {
      title: "Error",
      severity: "error",
      message: "Something went wrong.",
    };

    return false;
  }
}

export async function submitPassword() {
  const state = registrationPageStore.getProxy();
  if (!state.email || !state.password) return;

  const response = await sendRequest<RegistrationEndpointSignature>({
    route: "/registration",
    method: "POST",
    body: {
      stage: "Password",
      email: state.email,
      password: state.password,
      repeatedPassword: state.repeatPassword,
    },
    credentials: "include",
  });

  if (response.status === "SUCCESS") {
    registrationPageStore.update({});
    return true;
  }

  state.notification = {
    title: "Error",
    severity: "error",
    message: "Something went wrong.",
  };

  return false;
}

export function passwordIsValid() {
  const state = registrationPageStore.getSnapshot();
  const validation = state.passwordFieldValidation;

  return Boolean(
    state.password &&
    validation &&
    validation.hasDigit &&
    validation.hasLowercase &&
    validation.hasSpecial &&
    validation.hasUppercase &&
    !validation.hasInvalidChars,
  );
}
