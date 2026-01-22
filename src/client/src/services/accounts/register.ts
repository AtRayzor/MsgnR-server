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
}

export const registrationPageStore = createStore<RegistrationPageState>({});

export function submitEmail() {
  const state = registrationPageStore.getSnapshot();
  return Boolean(state.email);
}

export function submitPassword() {
  const state = registrationPageStore.getSnapshot();
  return Boolean(state.password);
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
