import { waitForUserToLoad } from "@services/accounts/wait-for-user-to-load";
import { type LoaderFunctionArgs, redirect } from "react-router";

export async function mainLoader({ request: { url } }: LoaderFunctionArgs) {
  const user = await waitForUserToLoad();
  const pathname = new URL(url).pathname;

  if (!user.isAuthenticated) {
    if (pathname === "/" || pathname.startsWith("/public")) {
      return;
    }

    throw redirect("/");
  }

  if (pathname.startsWith("/public/auth/sign-in")) {
    return;
  }

  switch (user.info?.accountStatus) {
    case "Created": {
      if (pathname.startsWith("/account/profile")) {
        break;
      }
      throw redirect("/account/profile/new/info");
    }
    case "Suspended": {
      throw Error("The current user is suspended");
    }
    case "Active": {
      if (pathname.startsWith("/app")) {
        break;
      }
      throw redirect("/app");
    }
  }
}
