import { createStore } from "free-state";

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
}

export const signInPageStore = createStore<SignInPageState>({});

export function submitSignInEmail() {
  const { email } = signInPageStore.getSnapshot();

  return Boolean(email);
}

export function submitSignInPassword() {
  const { password } = signInPageStore.getSnapshot();

  return Boolean(password);
}

export function updateSignInStep(targetStep: string | undefined) {
  if (!signInFlowSteps.includes(targetStep ?? "") && targetStep !== undefined) {
    throw Error("Not found.");
  }

  const state = signInPageStore.getProxy();
  state.previousStep = state.currentStep;
  state.currentStep = targetStep;
}
