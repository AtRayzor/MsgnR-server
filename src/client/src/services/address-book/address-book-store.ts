import type {ContactsResponseDto} from "@services/address-book/contact-dtos";
import {createStore} from "free-state";

export interface LoadedAddressBookState {
    isLoaded: true;
    contacts?: ContactsResponseDto[]
}



export interface NotLoadedAddressBookState {
    isLoaded: false;
}

export type AddressBookState = NotLoadedAddressBookState | LoadedAddressBookState;
export const addressBookStore = createStore<AddressBookState>({isLoaded: false});