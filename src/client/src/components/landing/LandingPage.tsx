import "./landing-page.scss";
import { TopNavbar } from "@components/common/TopNavbar.tsx";
import {LandingPageHeader} from "@components/landing/LandingPageHeader.tsx";

export function LandingPage() {
  return (
      <div className="landingPageScope">
          <div className="landing-page-layout">
              <div className="layout-nav">
                  <TopNavbar />
              </div>
              <div className="layout-header">
                  <div className="headerContentScope">
                      <LandingPageHeader />
                  </div>
              </div>
              <div className="layout-main">
                  <div className="mainContentScope">

                  </div>
              </div>
          </div>
      </div>
  );
}
