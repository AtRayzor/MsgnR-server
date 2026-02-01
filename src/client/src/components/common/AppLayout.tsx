import { Typography } from "@affine-ui/react/components";
import { useSnapshot } from "@free-state/react";
import { type UserState, userStore } from "@services/accounts/account-loaders";
import { appStore } from "@services/common/app-store";
import { useEffect } from "react";
import { Outlet, useLocation, useNavigate } from "react-router";
import app from "../../App";

const userUnauthenticatedEvent = userStore.createEvent(
  (userState, previousUserState) =>
    Boolean(
      userState.isLoaded &&
      previousUserState?.isLoaded &&
      !previousUserState?.isAuthenticated &&
      userState.isAuthenticated,
    ),
);

const authStatusChangeEvent = userStore.createEvent((state, previousState) => {
  return (
    state.isLoaded !== previousState?.isLoaded ||
    state.isAuthenticated !== previousState?.isAuthenticated ||
    (state.isLoaded &&
      state.isAuthenticated &&
      previousState.isAuthenticated &&
      state.info !== previousState.info) ||
    false
  );
});

authStatusChangeEvent.attach(() => {
  appStore.transform((state) => {
    if (state.status !== "Loading") {
      return state;
    }
    return { ...state, status: "Loaded" };
  });
});

export function AppLayout() {
  const navigate = useNavigate();
  const { status } = useSnapshot(appStore);
  const location = useLocation();

  useEffect(() => {
    const handler = () => {
      navigate("/");
    };

    userUnauthenticatedEvent.attach(handler);

    return () => {
      userUnauthenticatedEvent.detach(handler);
    };
  }, [navigate]);

  useEffect(() => {
    const handler = (user: UserState) => {
      if (!user.isAuthenticated) {
        if (
          location.pathname === "/" ||
          location.pathname.startsWith("/public/")
        ) {
          return;
        }

        navigate("/");

        return;
      }

      if(user.info?.emailStatus !== "Verified"){
        return;
      }

      if (
        user.info?.accountStatus === "Created"
      ) {
        if (location.pathname.startsWith("/public/auth/sign-in")) {
          return;
        }

        navigate("/account/profile/new/info");
      }

      if(user.info?.accountStatus === "Active") {
        if(location.pathname.startsWith("/app/messages")) {
          return;
        }

        navigate("/app/messages");
      }
    };

    authStatusChangeEvent.attach(handler);

    return () => {
      authStatusChangeEvent.detach(handler);
    };
  }, [location, navigate]);

  switch (status) {
    case "Loading": {
      return <Typography>Loading...</Typography>;
    }
    case "Loaded": {
      return <Outlet />;
    }
    case "Faulted": {
      return null;
    }
  }
}
