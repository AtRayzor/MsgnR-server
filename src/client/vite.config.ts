import react from "@vitejs/plugin-react";
import {defineConfig} from "vite";
import tsConfig from "vite-tsconfig-paths";
import {defineEnv} from "./defineEnv";

// https://vite.dev/config/

const { API_URL: apiUrl, HUB_URL: hubUrl, } = defineEnv();

export default defineConfig({
  plugins: [tsConfig(), react()],
  server: {
    port: 3005,
  },
  define: {
    "appConfig.serverApiUrl": JSON.stringify(apiUrl),
    "appConfig.serverHubUrl": JSON.stringify(hubUrl)
  },
});
