import {
  createBrowserRouter,
  createRoutesFromElements,
  Route,
} from "react-router";
import { AuthLayout } from "@components/accounts/AuthLayout.tsx";
import { Register } from "@components/accounts/Register.tsx";
import { registrationLoader } from "./loaders/registration-loader.ts";
import { SignIn } from "@components/accounts/SignIn.tsx";
import { signInLoader } from "@app/loaders/sign-in-loader.ts";
import { createInitialProfileLoader } from "@app/loaders/create-initial-profile-loader.ts";
import { CreateProfileFlow } from "@components/accounts/CreateProfileFlow.tsx";
import { LandingPage } from "@components/landing/LandingPage.tsx";

export const router = createBrowserRouter(
  createRoutesFromElements(
    <>
      <Route index element={<LandingPage />} />
      <Route path="public/auth" element={<AuthLayout />}>
        <Route
          path="sign-in/:step?"
          element={<SignIn />}
          loader={signInLoader}
        />
        <Route
          path="register/:step?"
          element={<Register />}
          loader={registrationLoader}
        />
        <Route path="password-reset" />
      </Route>
      <Route path="account" element={<AuthLayout />}>
        <Route
          path="profile/new/:step?"
          element={<CreateProfileFlow />}
          loader={createInitialProfileLoader}
        />
      </Route>
    </>,
  ),
);
