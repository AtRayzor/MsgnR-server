import { userStore } from "@services/accounts/account-loaders";

export const accountLoadedEvent = userStore.createEvent(
  (state, previousState) => Boolean(!previousState?.isLoaded && state.isLoaded),
);

export const userAuthenticatedEvent = userStore.createEvent(
  (state, previousState) =>
    Boolean(
      state.isLoaded &&
      state.isAuthenticated &&
      state.isAuthenticated !== previousState?.isAuthenticated,
    ),
);

export const userUnauthenticatedEvent = userStore.createEvent(
  (state, previousState) =>
    Boolean(
      state.isLoaded &&
      !state.isAuthenticated &&
      previousState?.isAuthenticated,
    ),
);

export const userProfileLoadedEvent = userStore.createEvent(
  (state, previousState) =>
    Boolean(
      (!previousState?.isLoaded ||
        !previousState.isAuthenticated ||
        !previousState.info) &&
      state.isLoaded &&
      state.isAuthenticated &&
      state.info,
    ),
);
