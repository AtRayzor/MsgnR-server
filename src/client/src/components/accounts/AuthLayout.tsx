import {IconButton, Row, Tooltip} from "@affine-ui/react/components";
import {HomeIcon} from "@components/icons/HomeIcon";
import {LoginIcon} from "@components/icons/LoginIcon";
import {PersonAddIcon} from "@components/icons/PersonAddIcon";
import {Link, Outlet} from "react-router";
import "./auth-layout.scss";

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
