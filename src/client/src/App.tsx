import {ApplyTheme, initializeTheme} from "@affine-ui/react/ui";
import {router} from "@app/Router";
import {RouterProvider} from "react-router";

const theme = initializeTheme({
  sourceColor: "#107ed8",
  generateColorScheme: true,
});

function App() {
  return (
    <ApplyTheme theme={theme}>
      <RouterProvider router={router} />
    </ApplyTheme>
  );
}

export default App;
