import { Link, Outlet } from "react-router";
import "./auth-layout.scss";
import { IconButton, Row, Tooltip } from "@affine-ui/react/components";
import { HomeIcon } from "@components/icons/HomeIcon.tsx";
import { PersonAddIcon } from "@components/icons/PersonAddIcon.tsx";
import { LoginIcon } from "@components/icons/LoginIcon.tsx";

export function AuthLayout() {
  return (
    <div className="authLayoutScope">
      <div className="auth-layout">
        <header className="layout-header">
          <Row className="layout-nav">
            <Tooltip variant="plain" text="Home" position="bottom">
              <IconButton to="#" component={Link}>
                <HomeIcon />
              </IconButton>
            </Tooltip>
            <Tooltip variant="plain" text="Register" position="bottom">
              <IconButton to="#" component={Link}>
                <PersonAddIcon />
              </IconButton>
            </Tooltip>
            <Tooltip variant="plain" text="Sign in" position="bottom">
              <IconButton to="#" component={Link}>
                <LoginIcon />
              </IconButton>
            </Tooltip>
          </Row>
        </header>
        <main>
          <div className="auth-main-container">
            <Outlet />
          </div>
        </main>
      </div>
    </div>
  );
}
