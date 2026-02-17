import "globals";
import type {EnvConfigurations} from "./config";

export function defineEnv(): EnvConfigurations {
  const env = process.env;
  const missingEnvVars = [];
  if (!env.SERVERAPI_HTTP && !env.SERVERAPI_HTTPS) {
    missingEnvVars.push("SERVERAPI_HTTP");
    missingEnvVars.push("SERVERAPI_HTTPS");
  }
  if (missingEnvVars.length === 1) {
    console.warn(`The environment variable ${missingEnvVars[0]} was not set.`);
  }
  if (missingEnvVars.length > 1) {
    const missingEnvVarsList = missingEnvVars.join(", ");
    console.warn(
      `The environment variables ${missingEnvVarsList} are missing.`,
    );
  }

  const apiBase = env.SERVERAPI_HTTPS ?? env.SERVERAPI_HTTP;

  return {
    API_URL: apiBase && `${apiBase}/api/v1`,
    HUB_URL: apiBase && `${apiBase}/hub`,
  };
}
