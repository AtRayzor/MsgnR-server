import {
    type CreateProfileFlowPageStep,
    createProfileFlowPageSteps,
    createProfileFlowPageStore,
} from "@services/accounts/create-profile-flow";
import {type LoaderFunctionArgs, redirect} from "react-router";

export function createInitialProfileLoader({
  params: { step },
}: LoaderFunctionArgs) {
  if (!step) {
    throw redirect("/account/profile/new/info");
  }

  if (!createProfileFlowPageSteps.includes(step)) {
    throw Error("Not found");
  }

  createProfileFlowPageStore.transform((state) => ({
    ...state,
    step: step as CreateProfileFlowPageStep,
  }));
}
