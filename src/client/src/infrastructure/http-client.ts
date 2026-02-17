import type { ProblemDetails } from "@core/types/ProblemDetails";
import { userStore } from "@services/accounts/account-loaders";
import * as path from "node:path";
import type {
  EndpointRequestParams,
  EndpointResponse,
  EndpointSignature,
} from "./EndpointSignature";

type HttpRequestParams<Signature extends EndpointSignature> =
  EndpointRequestParams<Signature> &
    Omit<RequestInit, "body" | "credentials" | "headers" | "method">;

export async function sendRequest<Signature extends EndpointSignature>(
  req: HttpRequestParams<Signature>,
): Promise<EndpointResponse<Signature>> {
  const {
    route,
    body: bodyObj,
    secure,
    sendAccessToken,
    headers: includedHeaders,
      searchParams,
    ...init
  } = req;

  const user = userStore.getSnapshot();
  const shouldSendToken = Boolean(secure || sendAccessToken);
  const authHeaders =
    shouldSendToken && user.isAuthenticated
      ? { Authorization: `Bearer ${user.accessToken}` }
      : {};

  if (shouldSendToken && !("Authorization" in authHeaders)) {
    return {
      status: "FAILURE",
      source: "CLIENT",
      message: "Access denied.",
    };
  }

  const headers = {
    ...(includedHeaders ?? {}),
    ...authHeaders,
    "Content-Type": "application/json",
  } as Record<string, string>;

  const url = urlFactory(route, searchParams)

  // Only include a body if provided (and JSON-serialize it)
  const body = bodyObj !== undefined ? JSON.stringify(bodyObj) : undefined;

  try {
    const response = await fetch(url, {
      ...(init as RequestInit),
      // Honor provided method and credentials; Signature constrains credentials
      method: (init as RequestInit).method,
      credentials: req.credentials,
      body,
      headers,
    });

    if (response.status >= 400) {
      // Attempt to parse ProblemDetails; provide a safe fallback if not JSON
      try {
        const contentType = response.headers.get("content-type") || "";
        if (contentType.includes("application/json")) {
          const problem = (await response.json()) as ProblemDetails;
          return { status: "FAILURE", source: "SERVER", problem };
        }

        return {
          status: "FAILURE",
          source: "CLIENT",
          message: "Content type not supported.",
        };
      } catch {
        return {
          status: "FAILURE",
          source: "CLIENT",
          message:
            "An unknown error occurred while trying to sendRequest the request.",
        };
      }
    }

    if (response.status === 202 || response.status === 204) {
      return {
        status: "SUCCESS",
        statusCode: response.status,
      };
    }

    if (response.status !== 200 && response.status !== 201) {
      return {
        status: "FAILURE",
        source: "CLIENT",
        message: "Invalid status code returned by the server.",
      };
    }

    try {
      const payload = (await response.json()) as Signature["response"];
      return { status: "SUCCESS", statusCode: response.status, payload };
    } catch (err) {
      const parseError =
        err instanceof Error
          ? err.message
          : "An unknown error occurred while trying to deserialize the response.";
      return {
        status: "FAILURE",
        source: "CLIENT",
        message: parseError,
      };
    }
  } catch (err: unknown) {
    if (err instanceof DOMException && err.name === "AbortError") {
      return {
        status: "FAILURE",
        source: "CLIENT",
        message: err.message || "The request was aborted",
      };
    }

    if (err instanceof TypeError) {
      return {
        status: "FAILURE",
        source: "CLIENT",
        message:
          err.message || "A network error occurred while making the request",
      };
    }

    const unknownErrorMessage =
      "An unknow error occurred while trying to fulfil the HTTP request.";

    if (err instanceof Error) {
      return {
        status: "FAILURE",
        source: "CLIENT",
        message: err.message || unknownErrorMessage,
      };
    }

    if (typeof err === "string") {
      return { status: "FAILURE", source: "CLIENT", message: err };
    }

    return {
      status: "FAILURE",
      source: "CLIENT",
      message: unknownErrorMessage,
    };
  }
}

function urlFactory(route: string, searchParams?: Record<string, string>) {
  const routeString = `${appConfig.serverApiUrl}${String(route).startsWith("/") ? "" : "/"}${route}`;
  const searchParamEntries = searchParams && Object.entries(searchParams);

  if (!searchParamEntries || searchParamEntries.length === 0) {
    return routeString;
  }

  const url = new URL(routeString);
  for (const [key, value] of searchParamEntries) {
    url.searchParams.set(key, value);
  }

  return url.toString();
}
