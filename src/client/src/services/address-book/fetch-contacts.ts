import type {EndpointSignature} from "@infrastructure/EndpointSignature";
import {sendRequest} from "@infrastructure/http-client";
import type {ContactsQueryEndpointResponseModel} from "@services/address-book/address-book-endpoint-contracts";
import {addressBookStore} from "@services/address-book/address-book-store";

interface UserContactsQueryEndpointSignature extends EndpointSignature {
  apiRoute: "/address-book/contacts";
  method: "GET";
  secure: true;
  response: ContactsQueryEndpointResponseModel[];
}
export async function fetchContacts() {
  const result = await sendRequest<UserContactsQueryEndpointSignature>({
    route: "/address-book/contacts",
    method: "GET",
    secure: true,
  });

  if (result.status !== "SUCCESS" || result.statusCode !== 200) {
    return false;
  }

  addressBookStore.transform((state) =>
    state.isLoaded
      ? {
          ...state,
          contacts: result.payload,
        }
      : { isLoaded: true, contacts: result.payload },
  );

  return true;
}
