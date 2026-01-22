import { createStore } from "free-state";

export type CreateProfileFlowPageStep = "info" | "success";

export const createProfileFlowPageSteps: string[] = [
  "info",
  "success",
] satisfies CreateProfileFlowPageStep[];

export type PhoneNumberType = "cellular" | "landline";
export interface PhoneNumber {
  number: string;
  type: PhoneNumberType;
}

export interface Location {
  country?: string;
  city?: string;
  state?: string;
}

export interface Image {
  fileName: string;
  data: string;
}

export interface CreateProfileFlowPageState {
  step?: CreateProfileFlowPageStep;
  userName?: string;
  userNameFieldError?: string;
  givenName?: string;
  givenNameFieldError?: string;
  familyName?: string;
  familyNameFieldError?: string;
  phoneNumber?: PhoneNumber;
  phoneNumberFieldError?: string;
  profilePhoto?: Image;
  profilePhotoError?: string;
  location?: Location;
  locationFieldError?: string;
  birthdate?: string;
  birthdateFieldError?: string;
}

export const createProfileFlowPageStore =
  createStore<CreateProfileFlowPageState>({});

export function submitUserInfo() {
  const state = createProfileFlowPageStore.getSnapshot();
  return Boolean(
    !state.userNameFieldError &&
    !state.givenNameFieldError &&
    !state.familyNameFieldError &&
    !state.phoneNumberFieldError,
  );
}

export function submitProfileDetails() {
  const state = createProfileFlowPageStore.getSnapshot();
  return Boolean(!state.birthdateFieldError && !state.locationFieldError);
}

export function submitProfilePhoto() {
  const state = createProfileFlowPageStore.getSnapshot();
  return Boolean(!state.birthdateFieldError && !state.locationFieldError);
}
