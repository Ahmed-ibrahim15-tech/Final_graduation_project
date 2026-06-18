/// <reference types="vite/client" />

interface ImportMetaEnv {
  /** Base URL of the OpenFin backend. Defaults to the deployed Vercel API. */
  readonly VITE_API_URL?: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
