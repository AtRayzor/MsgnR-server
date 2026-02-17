import {createStore} from "free-state";
import type {NavigateFunction} from "react-router";

export type AppStatus = "Loading" | "Loaded" | "Faulted";

interface AppStateBase {
  status: AppStatus;
}

export interface LoadingAppState extends AppStateBase {
  status: "Loading";
}

export interface LoadedAppState extends AppStateBase {
  status: "Loaded";
  navigate?: NavigateFunction | null;
}

export interface FaultedAppState {
  status: "Faulted";
}

export type AppState = LoadingAppState | LoadedAppState | FaultedAppState;
export const appStore = createStore<AppState>({ status: "Loading" });
