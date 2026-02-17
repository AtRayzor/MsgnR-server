import type { ProblemDetails } from "@core//types/ProblemDetails";

export type HTTPMethod =
  | "GET"
  | "POST"
  | "PUT"
  | "DELETE"
  | "PATCH"
  | "OPTIONS"
  | "HEAD";

export interface EndpointSignature<Request = unknown, Response = unknown> {
  readonly apiRoute: string;
  readonly method: HTTPMethod;
  readonly secure?: boolean;
  readonly sendAccessToken?: boolean;
  readonly request?: Request;
  readonly response?: Response;
  readonly credentials?: "include" | "omit";
  readonly searchParams?: Record<string, string>;
  readonly requiredHeaders?: Record<string, string>;
}

export type EndpointRequestParams<Signature extends EndpointSignature> = {
  readonly route: Signature["apiRoute"];
  readonly method: Signature["method"];
} & (Signature["request"] extends object
  ? { body: Signature["request"] }
  : { body?: Signature["request"] }) &
  (Signature["searchParams"] extends object
    ? { searchParams: Signature["searchParams"] }
    : { searchParams?: Signature["searchParams"] }) &
  (Signature["credentials"] extends "include"
    ? { credentials: Signature["credentials"] }
    : { credentials?: Signature["credentials"] }) &
  (Signature["secure"] extends true
    ? { secure: Signature["secure"] }
    : { secure?: Signature["secure"] }) &
  (Signature["sendAccessToken"] extends true
    ? { sendAccessToken: Signature["sendAccessToken"] }
    : { sendAccessToken?: Signature["sendAccessToken"] }) &
  (Signature["requiredHeaders"] extends object
    ? { headers: Signature["requiredHeaders"] & Record<string, string> }
    : { headers?: Record<string, string> });

export type EndpointSuccessResponse<Signature extends EndpointSignature> =
  | { status: "SUCCESS"; statusCode: 200 | 201; payload: Signature["response"] }
  | { status: "SUCCESS"; statusCode: 202 | 204 };

export type EndpointFailureResponse =
  | {
      status: "FAILURE";
      source: "CLIENT";
      message: string;
    }
  | {
      status: "FAILURE";
      source: "SERVER";
      problem: ProblemDetails;
    };

export type EndpointResponse<Signature extends EndpointSignature> =
  | EndpointSuccessResponse<Signature>
  | EndpointFailureResponse;
