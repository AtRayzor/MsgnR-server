import {ApplyTheme, initializeTheme} from "@affine-ui/react/ui";
import {RouterProvider} from "react-router";
import {router} from "./app/Router.tsx";

const theme = initializeTheme({sourceColor: "#107ed8", generateColorScheme: true});

function App() {
  return (
      <ApplyTheme theme={theme}>
        <RouterProvider router={router} />
      </ApplyTheme>
  )
}

export default App
