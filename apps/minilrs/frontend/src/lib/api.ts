export interface BasicCredentials {
  username: string;
  secret: string;
}

export interface DashboardSummary {
  totalStatements: number;
  uniqueLearners: number;
  completionRate: number;
}

export interface VerbCount {
  verb: string;
  count: number;
}

export interface StatementFeedItem {
  id: string;
  actor: string;
  verb: string;
  object: string;
  stored: string;
  payload: Record<string, unknown>;
}

export interface CredentialRecord {
  id: string;
  name: string;
  scopes: string[];
  createdAt: string;
}

export type CreatedCredential = CredentialRecord & {
  secret: string;
};

export interface XApiStatementResult {
  statements: Record<string, unknown>[];
  more?: string;
}

export interface StatementQueryParams {
  agent?: string;
  verb?: string;
  activity?: string;
  since?: string;
  until?: string;
  registration?: string;
  statementId?: string;
  voidedStatementId?: string;
  limit?: number;
  offset?: number;
  ascending?: boolean;
}

export class ApiError extends Error {
  constructor(
    public readonly status: number,
    public readonly body: unknown,
  ) {
    super(`API request failed with status ${status}`);
  }
}

const toBasicAuth = (credentials: BasicCredentials) =>
  `Basic ${btoa(`${credentials.username}:${credentials.secret}`)}`;

export class ApiClient {
  constructor(private readonly getCredentials: () => BasicCredentials | null) {}

  private async request<T>(path: string, init?: RequestInit): Promise<T> {
    const credentials = this.getCredentials();
    const headers = new Headers(init?.headers);
    headers.set("Accept", "application/json");

    if (credentials) {
      headers.set("Authorization", toBasicAuth(credentials));
    }

    const response = await fetch(path, { ...init, headers });
    const raw = await response.text();
    const body = raw ? (JSON.parse(raw) as unknown) : null;

    if (!response.ok) {
      throw new ApiError(response.status, body);
    }

    return body as T;
  }

  getDashboardSummary() {
    return this.request<DashboardSummary>("/api/dashboard/summary");
  }

  getTopVerbs(limit = 7) {
    return this.request<VerbCount[]>(`/api/dashboard/top-verbs?limit=${limit}`);
  }

  getStatementFeed(limit = 20, offset = 0) {
    return this.request<StatementFeedItem[]>(
      `/api/dashboard/statements?limit=${limit}&offset=${offset}`,
    );
  }

  listCredentials() {
    return this.request<CredentialRecord[]>("/api/credentials");
  }

  createCredential(payload: { name: string; scopes: string[] }) {
    return this.request<CreatedCredential>("/api/credentials", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });
  }

  revokeCredential(id: string) {
    return this.request<void>(`/api/credentials/${id}`, {
      method: "DELETE",
    });
  }

  queryStatements(params: StatementQueryParams) {
    const searchParams = new URLSearchParams();

    Object.entries(params).forEach(([key, value]) => {
      if (value !== undefined && value !== "") {
        searchParams.set(key, String(value));
      }
    });

    return this.request<XApiStatementResult>(`/xapi/statements?${searchParams.toString()}`);
  }
}
