import type { FormEvent } from "react";
import { useCallback, useEffect, useMemo, useState } from "react";

import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import type { ApiError, CreatedCredential, CredentialRecord } from "@/lib/api";
import { useApi } from "@/lib/api-context";

const defaultScopes = ["statements:read", "statements:write", "dashboard:read"];

export const CredentialsPage = () => {
  const { api } = useApi();
  const [name, setName] = useState("");
  const [scopesInput, setScopesInput] = useState(defaultScopes.join(","));
  const [credentials, setCredentials] = useState<CredentialRecord[]>([]);
  const [newCredential, setNewCredential] = useState<CreatedCredential | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  const loadCredentials = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const records = await api.listCredentials();
      setCredentials(records);
    } catch (err) {
      const requestError = err as ApiError;
      setError(`Failed to load credentials (${requestError.status}).`);
    } finally {
      setLoading(false);
    }
  }, [api]);

  useEffect(() => {
    void loadCredentials();
  }, [loadCredentials]);

  const parsedScopes = useMemo(
    () =>
      scopesInput
        .split(",")
        .map((scope) => scope.trim())
        .filter(Boolean),
    [scopesInput],
  );

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    if (!name || parsedScopes.length === 0) {
      return;
    }
    setSubmitting(true);
    setError(null);
    try {
      const created = await api.createCredential({ name, scopes: parsedScopes });
      setNewCredential(created);
      setName("");
      await loadCredentials();
    } catch (err) {
      const requestError = err as ApiError;
      setError(`Failed to create credential (${requestError.status}).`);
    } finally {
      setSubmitting(false);
    }
  };

  const handleRevoke = async (id: string) => {
    try {
      await api.revokeCredential(id);
      await loadCredentials();
    } catch (err) {
      const requestError = err as ApiError;
      setError(`Failed to revoke credential (${requestError.status}).`);
    }
  };

  return (
    <div className="space-y-5">
      <Card>
        <CardHeader>
          <CardTitle>Create credential</CardTitle>
        </CardHeader>
        <CardContent>
          <form className="grid gap-2 md:grid-cols-[1fr_2fr_auto]" onSubmit={handleSubmit}>
            <Input
              aria-label="Credential name"
              placeholder="service-ingestor"
              value={name}
              onChange={(event) => setName(event.target.value)}
            />
            <Input
              aria-label="Credential scopes"
              placeholder="statements:read, statements:write"
              value={scopesInput}
              onChange={(event) => setScopesInput(event.target.value)}
            />
            <Button disabled={submitting} type="submit">
              {submitting ? "Creating..." : "Create"}
            </Button>
          </form>
          {newCredential ? (
            <div className="mt-4 rounded-lg border border-emerald-800 bg-emerald-950/50 p-3 text-sm text-emerald-200">
              <p className="font-semibold">Secret shown once</p>
              <p className="mt-1 break-all">
                {newCredential.name}: <code>{newCredential.secret}</code>
              </p>
            </div>
          ) : null}
          {error ? <p className="mt-3 text-sm text-rose-300">{error}</p> : null}
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>Existing credentials</CardTitle>
        </CardHeader>
        <CardContent>
          {loading ? <p className="text-sm text-slate-400">Loading credentials...</p> : null}
          <div className="space-y-2">
            {credentials.map((record) => (
              <div
                key={record.id}
                className="flex flex-col gap-3 rounded-lg border border-slate-800 bg-slate-900 p-3 md:flex-row md:items-center md:justify-between"
              >
                <div className="space-y-2">
                  <p className="font-medium text-slate-100">{record.name}</p>
                  <div className="flex flex-wrap gap-1">
                    {record.scopes.map((scope) => (
                      <Badge key={scope}>{scope}</Badge>
                    ))}
                  </div>
                </div>
                <Button variant="destructive" onClick={() => handleRevoke(record.id)}>
                  Revoke
                </Button>
              </div>
            ))}
          </div>
        </CardContent>
      </Card>
    </div>
  );
};
