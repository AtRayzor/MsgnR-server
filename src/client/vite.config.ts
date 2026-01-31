import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import tsConfig from "vite-tsconfig-paths";
import { defineEnv } from "./defineEnv.ts";

// https://vite.dev/config/

const { API_URL: apiUrl } = defineEnv();

export default defineConfig({
  plugins: [tsConfig(), react()],
  server: {
    port: 3005,
  },
  define: {
    "appConfig.serverApiUrl": JSON.stringify(apiUrl)
  },
});
