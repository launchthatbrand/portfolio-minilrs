import { Fragment, useEffect, useMemo, useState } from "react";

import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import type { ApiError, StatementFeedItem } from "@/lib/api";
import { useApi } from "@/lib/api-context";

const pageSize = 20;

export const StatementsPage = () => {
  const { api } = useApi();
  const [offset, setOffset] = useState(0);
  const [verb, setVerb] = useState("");
  const [activity, setActivity] = useState("");
  const [items, setItems] = useState<StatementFeedItem[]>([]);
  const [expanded, setExpanded] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let mounted = true;

    const load = async () => {
      setLoading(true);
      setError(null);
      try {
        const response = await api.getStatementFeed(pageSize, offset);
        if (!mounted) {
          return;
        }
        setItems(response);
      } catch (err) {
        const requestError = err as ApiError;
        if (!mounted) {
          return;
        }
        setError(`Failed to load statements (${requestError.status}).`);
      } finally {
        if (mounted) {
          setLoading(false);
        }
      }
    };

    void load();
    return () => {
      mounted = false;
    };
  }, [api, offset]);

  const filteredItems = useMemo(
    () =>
      items.filter(
        (item) =>
          (!verb || item.verb.toLowerCase().includes(verb.toLowerCase())) &&
          (!activity || item.object.toLowerCase().includes(activity.toLowerCase())),
      ),
    [activity, items, verb],
  );

  return (
    <Card>
      <CardHeader>
        <CardTitle>Statements</CardTitle>
      </CardHeader>
      <CardContent className="space-y-4">
        <div className="grid gap-2 md:grid-cols-2">
          <Input
            aria-label="Verb filter"
            placeholder="Filter by verb"
            value={verb}
            onChange={(event) => setVerb(event.target.value)}
          />
          <Input
            aria-label="Activity filter"
            placeholder="Filter by activity"
            value={activity}
            onChange={(event) => setActivity(event.target.value)}
          />
        </div>
        {loading ? <p className="text-sm text-slate-400">Loading statements...</p> : null}
        {error ? <p className="text-sm text-rose-300">{error}</p> : null}
        <div className="overflow-x-auto rounded-lg border border-slate-800">
          <table className="w-full min-w-[860px] text-left text-sm">
            <thead className="bg-slate-900">
              <tr className="text-slate-300">
                <th className="px-3 py-2 font-medium">Actor</th>
                <th className="px-3 py-2 font-medium">Verb</th>
                <th className="px-3 py-2 font-medium">Object</th>
                <th className="px-3 py-2 font-medium">Stored</th>
                <th className="px-3 py-2 font-medium">Payload</th>
              </tr>
            </thead>
            <tbody>
              {filteredItems.map((item) => (
                <Fragment key={item.id}>
                  <tr
                    className="border-t border-slate-800 text-slate-200 hover:bg-slate-900/60"
                  >
                    <td className="px-3 py-2">{item.actor}</td>
                    <td className="px-3 py-2">
                      <Badge>{item.verb}</Badge>
                    </td>
                    <td className="px-3 py-2">{item.object}</td>
                    <td className="px-3 py-2 text-slate-400">
                      {new Date(item.stored).toLocaleString()}
                    </td>
                    <td className="px-3 py-2">
                      <Button
                        variant="ghost"
                        onClick={() =>
                          setExpanded((current) => (current === item.id ? null : item.id))
                        }
                      >
                        {expanded === item.id ? "Hide JSON" : "View JSON"}
                      </Button>
                    </td>
                  </tr>
                  {expanded === item.id ? (
                    <tr className="border-t border-slate-800 bg-slate-950/80">
                      <td className="px-3 py-3" colSpan={5}>
                        <pre className="max-h-72 overflow-auto rounded-md border border-slate-700 bg-slate-950 p-3 text-xs text-slate-300">
                          {JSON.stringify(item.payload, null, 2)}
                        </pre>
                      </td>
                    </tr>
                  ) : null}
                </Fragment>
              ))}
            </tbody>
          </table>
        </div>
        <div className="flex items-center justify-end gap-2">
          <Button
            variant="secondary"
            disabled={offset === 0}
            onClick={() => setOffset((current) => Math.max(0, current - pageSize))}
          >
            Previous
          </Button>
          <Button
            variant="secondary"
            disabled={items.length < pageSize}
            onClick={() => setOffset((current) => current + pageSize)}
          >
            Next
          </Button>
        </div>
      </CardContent>
    </Card>
  );
};
