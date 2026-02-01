import {
  Avatar,
  Button,
  Menu,
  MenuItem,
  Row,
} from "@affine-ui/react/components";
import "./top-navbar.scss";
import { userStore } from "@services/accounts/account-loaders";
import { Link } from "react-router";
import { handleSignOut } from "@services/accounts/sign-out";
import { type MouseEventHandler, useState } from "react";
import { useSnapshot } from "@free-state/react";
import { LogoutIcon } from "@components/icons/LogoutIcon";
import brandSrc from "@assets/brand.png";

function UnauthenticatedAccountArea() {
  const user = useSnapshot(userStore);

  if (user.isAuthenticated) {
    return null;
  }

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
  const [anchorEl, setAnchorEl] = useState<HTMLElement | null>(null);
  const [menuOpen, setMenuOpen] = useState(false);
  const user = useSnapshot(userStore);

  const handleMenuToggleClick: MouseEventHandler<HTMLButtonElement> = (e) => {
    if (!anchorEl && e.target) {
      setAnchorEl(e.target as HTMLElement);
    }

    setMenuOpen((current) => !current);
  };

  if (!user.isAuthenticated || !user.info) {
    return null;
  }

  return (
    <div>
      <button onClick={handleMenuToggleClick}>
        <Avatar variant="outlined" identity={user.info.displayName ?? ""} />
      </button>

      <Menu
        open={menuOpen}
        anchorEl={anchorEl}
        onClose={() => setMenuOpen(false)}
      >
        <MenuItem leadingIcon={<LogoutIcon />} onClick={handleSignOut}>
          Sign out
        </MenuItem>
      </Menu>
    </div>
  );
}

export function AccountArea() {
  return (
    <>
      <AuthenticatedAccountArea />
      <UnauthenticatedAccountArea />
    </>
  );
}

function Brand() {
  return (
    <Link className="brand" to="/">
      <img src={brandSrc} alt="MessageR logo image" />
    </Link>
  );
}

export function TopNavbar() {
  return (
    <div className="topNavbarScope">
      <Row
        component="nav"
        alignItems="center"
        justifyContent="space-between"
        className="top-navbar"
      >
        <Brand />
        <AccountArea />
      </Row>
    </div>
  );
}
