import "./landing-page.scss";
import { TopNavbar } from "@components/common/TopNavbar.tsx";

export function LandingPage() {
  return (
    <div className="landing-page-layout">
      <div className="layout-nav">
        <TopNavbar />
      </div>
      <header className="layout-header">Header</header>
      <main className="layout-main">Main Content</main>
    </div>
  );
}
