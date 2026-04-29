import {
  createContext,
  useContext,
  useMemo,
  useState,
} from "react";
import type { ReactNode } from "react";

import { ApiClient } from "@/lib/api";
import type { BasicCredentials } from "@/lib/api";

interface ApiContextValue {
  api: ApiClient;
  credentials: BasicCredentials | null;
  setCredentials: (credentials: BasicCredentials | null) => void;
}

const CREDENTIAL_STORAGE_KEY = "minilrs.credentials";

const parseStoredCredentials = (): BasicCredentials | null => {
  try {
    const raw = localStorage.getItem(CREDENTIAL_STORAGE_KEY);
    if (!raw) {
      return null;
    }
    const parsed = JSON.parse(raw) as BasicCredentials;
    if (!parsed.username || !parsed.secret) {
      return null;
    }
    return parsed;
  } catch {
    return null;
  }
};

const ApiContext = createContext<ApiContextValue | null>(null);

export const ApiProvider = ({ children }: { children: ReactNode }) => {
  const [credentials, setCredentialState] = useState<BasicCredentials | null>(() =>
    parseStoredCredentials(),
  );

  const setCredentials = (nextCredentials: BasicCredentials | null) => {
    setCredentialState(nextCredentials);
    if (!nextCredentials) {
      localStorage.removeItem(CREDENTIAL_STORAGE_KEY);
      return;
    }
    localStorage.setItem(CREDENTIAL_STORAGE_KEY, JSON.stringify(nextCredentials));
  };

  const api = useMemo(
    () =>
      new ApiClient(() => {
        return credentials;
      }),
    [credentials],
  );

  const value = useMemo(
    () => ({
      api,
      credentials,
      setCredentials,
    }),
    [api, credentials],
  );

  return <ApiContext.Provider value={value}>{children}</ApiContext.Provider>;
};

export const useApi = () => {
  const context = useContext(ApiContext);
  if (!context) {
    throw new Error("useApi must be used within ApiProvider.");
  }
  return context;
};
