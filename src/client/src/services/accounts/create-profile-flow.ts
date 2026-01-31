import {createStore} from "free-state";
import {sendRequest} from "@infrastructure/http-client.ts";
import type {CreateProfileEndpointSignature} from "@services/accounts/account-endpoint-signatures.ts";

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
  givenName?: string;
  givenNameFieldError?: string;
  familyName?: string;
  familyNameFieldError?: string;
  displayName?: string;
  displayNameFieldError?: string;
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

export async function submitUserInfo() {
  const {
    givenName,
    givenNameFieldError,
    familyNameFieldError,
    familyName,
    displayName,
    phoneNumberFieldError,
    phoneNumber,
    displayNameFieldError,
    birthdate,
    birthdateFieldError,
  } = createProfileFlowPageStore.getSnapshot();

  if (
    displayNameFieldError ||
    givenNameFieldError ||
    familyNameFieldError ||
    phoneNumberFieldError ||
    birthdateFieldError ||
    !givenName ||
    !familyName ||
    !displayName ||
    !birthdate
  ) {
    return;
  }

  const response = await sendRequest<CreateProfileEndpointSignature>({
    route: "/accounts/profiles",
    method: "POST",
    body: {
      givenName,
      familyName,
      displayName,
      birthdate,
      phoneNumber: phoneNumber?.number,
    },
  });

  return response.status === "SUCCESS";
}
