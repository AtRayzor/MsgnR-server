import {
  Avatar,
  Button,
  Menu,
  MenuItem,
  Row,
} from "@affine-ui/react/components";
import "./top-navbar.scss";
import { userStore } from "@services/accounts/account-loaders.ts";
import { Link } from "react-router";
import { handleSignOut } from "@services/accounts/sign-out.ts";
import { useState } from "react";

function UnauthenticatedAccountArea() {
  return (
    <Row gap={4}>
      <Button
        to="public/auth/register/identity"
        component={Link}
        variant="text"
      >
        Register
      </Button>
      <Button to="/public/auth/sign-in/identity" component={Link}>
        Sign in
      </Button>
    </Row>
  );
}

function AuthenticatedAccountArea() {
  const [menuOpen, setMenuOpen] = useState(false);
  const user = userStore.getSnapshot();
  if (!user.isAuthenticated) {
    return null;
  }

  const handleMenuToggleClick = () => {
    setMenuOpen((current) => !current);
  };

  return (
    <>
      <Avatar
        onClick={handleMenuToggleClick}
        identity={user.info.displayName}
      />

      <Menu open={menuOpen}>
        <MenuItem onClick={handleSignOut}></MenuItem>
      </Menu>
    </>
  );
}

export function AccountArea() {
  const user = userStore.getSnapshot();

  return (
    <>
      {user.isAuthenticated ? (
        <AuthenticatedAccountArea />
      ) : (
        <UnauthenticatedAccountArea />
      )}
    </>
  );
}

export function TopNavbar() {
  return (
    <div className="topNavbarScope">
      <Row
        component="nav"
        alignItems="center"
        justifyContent="end"
        className="top-navbar"
      >
        <AccountArea />
      </Row>
    </div>
  );
}
