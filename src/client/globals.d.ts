declare namespace NodeJs {
  export interface ProcessEnv {
    SERVERAPI_HTTP?: string;
    SERVERAPI_HTTPS?: string;
  }

  export interface Process {
    env: ProcessEnv;
  }
}
