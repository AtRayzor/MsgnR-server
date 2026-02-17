import { appRouteLoader } from "@app/loaders/app-route-loaders";
import {
  contactsPageLoader,
  conversationsLayoutLoader,
  userConversationsPageLoader,
} from "@app/loaders/conversations-layout-loaders";
import { createInitialProfileLoader } from "@app/loaders/create-initial-profile-loader";
import { mainLoader } from "@app/loaders/main-loaders";
import { signInLoader } from "@app/loaders/sign-in-loader";
import { AuthLayout } from "@components/accounts/AuthLayout";
import { CreateProfileFlow } from "@components/accounts/CreateProfileFlow";
import { Register } from "@components/accounts/Register";
import { SignIn } from "@components/accounts/SignIn";
import { AppLayout } from "@components/common/AppLayout";
import { LandingPage } from "@components/landing/LandingPage";
import { ConversationsLayout } from "@components/Layouts/ConversationsLayout";
import { ConversationsPage } from "@components/pages/ConversationsPage";
import {
  createBrowserRouter,
  createRoutesFromElements,
  Route,
} from "react-router";
import { registrationLoader } from "./loaders/registration-loader";

export const router = createBrowserRouter(
  createRoutesFromElements(
    <Route path="/" element={<AppLayout />} loader={mainLoader}>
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
      <Route path="app" loader={appRouteLoader}>
        <Route
          path="chats"
          loader={conversationsLayoutLoader}
          element={<ConversationsLayout />}
        >
          <Route
            path="active/*"
            loader={userConversationsPageLoader}
            element={<ConversationsPage />}
          />
          <Route path="contacts/*" loader={contactsPageLoader} />
        </Route>
        <Route path="settings" />
      </Route>
    </Route>,
  ),
);
