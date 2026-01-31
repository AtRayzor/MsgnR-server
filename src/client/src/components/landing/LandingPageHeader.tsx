import "./landing-page.scss";
import { Column, Typography } from "@affine-ui/react/components";

export function LandingPageHeader() {
  return (
    <Column component="header" alignItems="center">
      <Typography variant="display" size="lg">
          Welcome to MessageR
      </Typography>
      <Typography variant="headline" size="md" color="onSurfaceVariant">
          A messaging app built with .NET and ReactJS.
      </Typography>
    </Column>
  );
}
