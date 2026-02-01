import { createInitialProfileLoader } from "@app/loaders/create-initial-profile-loader";
import { signInLoader } from "@app/loaders/sign-in-loader";
import { AuthLayout } from "@components/accounts/AuthLayout";
import { CreateProfileFlow } from "@components/accounts/CreateProfileFlow";
import { Register } from "@components/accounts/Register";
import { SignIn } from "@components/accounts/SignIn";
import { AppLayout } from "@components/common/AppLayout";
import { LandingPage } from "@components/landing/LandingPage";
import { MessagesPage } from "@components/pages/MessagesPage";
import {
  createBrowserRouter,
  createRoutesFromElements,
  Route,
} from "react-router";
import { registrationLoader } from "./loaders/registration-loader";

export const router = createBrowserRouter(
  createRoutesFromElements(
    <Route path="/" element={<AppLayout />}>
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
      <Route path="app">
        <Route path="messages" element={<MessagesPage />}  />
      </Route>
    </Route>,
  ),
);
