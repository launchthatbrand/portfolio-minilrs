import { useEffect, useMemo, useState } from "react";
import {
  Bar,
  BarChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";

import type { ApiError, DashboardSummary, VerbCount } from "@/lib/api";
import { useApi } from "@/lib/api-context";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";

const formatPercent = (value: number) => `${(value * 100).toFixed(1)}%`;

export const DashboardPage = () => {
  const { api } = useApi();
  const [summary, setSummary] = useState<DashboardSummary | null>(null);
  const [topVerbs, setTopVerbs] = useState<VerbCount[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let mounted = true;

    const load = async () => {
      setLoading(true);
      setError(null);
      try {
        const [summaryResponse, verbsResponse] = await Promise.all([
          api.getDashboardSummary(),
          api.getTopVerbs(),
        ]);
        if (!mounted) {
          return;
        }
        setSummary(summaryResponse);
        setTopVerbs(verbsResponse);
      } catch (err) {
        const requestError = err as ApiError;
        if (!mounted) {
          return;
        }
        setError(
          `Failed to load dashboard metrics (${requestError.status}).`,
        );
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
  }, [api]);

  const metricTiles = useMemo(() => {
    if (!summary) {
      return [];
    }
    return [
      {
        label: "Total statements",
        value: summary.totalStatements.toLocaleString(),
      },
      {
        label: "Unique learners",
        value: summary.uniqueLearners.toLocaleString(),
      },
      {
        label: "Completion rate",
        value: formatPercent(summary.completionRate),
      },
    ];
  }, [summary]);

  if (loading) {
    return <p className="text-sm text-slate-400">Loading dashboard...</p>;
  }

  if (error) {
    return <p className="text-sm text-rose-300">{error}</p>;
  }

  return (
    <div className="space-y-5">
      <section className="grid gap-4 md:grid-cols-3">
        {metricTiles.map((tile) => (
          <Card key={tile.label}>
            <CardHeader>
              <CardDescription>{tile.label}</CardDescription>
              <CardTitle className="text-3xl">{tile.value}</CardTitle>
            </CardHeader>
          </Card>
        ))}
      </section>

      <Card>
        <CardHeader>
          <CardTitle>Top verbs</CardTitle>
          <CardDescription>Most frequent verbs in recent statements</CardDescription>
        </CardHeader>
        <CardContent className="h-80">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={topVerbs}>
              <CartesianGrid stroke="#334155" strokeDasharray="3 3" />
              <XAxis dataKey="verb" stroke="#94a3b8" tick={{ fontSize: 12 }} />
              <YAxis stroke="#94a3b8" tick={{ fontSize: 12 }} />
              <Tooltip
                contentStyle={{
                  backgroundColor: "#020617",
                  border: "1px solid #334155",
                  borderRadius: "10px",
                }}
              />
              <Bar dataKey="count" fill="#38bdf8" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </CardContent>
      </Card>
    </div>
  );
};
