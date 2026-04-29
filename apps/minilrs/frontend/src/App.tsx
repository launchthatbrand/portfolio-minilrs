import type { FormEvent} from "react";
import { useMemo, useState } from "react";
import { NavLink, Outlet } from "react-router-dom";

import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { useApi } from "@/lib/api-context";

const navItems = [
  { to: "/", label: "Dashboard" },
  { to: "/statements", label: "Statements" },
  { to: "/credentials", label: "Credentials" },
];

export const App = () => {
  const { credentials, setCredentials } = useApi();
  const [username, setUsername] = useState(credentials?.username ?? "");
  const [secret, setSecret] = useState(credentials?.secret ?? "");

  const hasCredentials = Boolean(credentials);
  const authStatus = useMemo(
    () =>
      hasCredentials
        ? `Authenticated as ${credentials?.username}`
        : "No credentials configured",
    [credentials?.username, hasCredentials],
  );

  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    if (!username || !secret) {
      return;
    }
    setCredentials({ username, secret });
  };

  const handleClear = () => {
    setCredentials(null);
    setSecret("");
  };

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100">
      <div className="mx-auto flex w-full max-w-7xl flex-col gap-6 px-4 py-6 md:px-8">
        <header className="rounded-2xl border border-slate-800 bg-slate-900/80 p-4 shadow-xl shadow-slate-950/30">
          <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
            <div className="space-y-1">
              <h1 className="text-xl font-semibold text-slate-50">MiniLRS</h1>
              <p className="text-sm text-slate-400">
                xAPI 1.0.3 Learning Record Store dashboard
              </p>
            </div>
            <form
              className="grid w-full gap-2 md:grid-cols-[1fr_1fr_auto_auto] lg:max-w-2xl"
              onSubmit={handleSubmit}
            >
              <Input
                aria-label="Credential username"
                placeholder="Credential name"
                value={username}
                onChange={(event) => setUsername(event.target.value)}
              />
              <Input
                aria-label="Credential secret"
                placeholder="Credential secret"
                type="password"
                value={secret}
                onChange={(event) => setSecret(event.target.value)}
              />
              <Button type="submit">Set Auth</Button>
              <Button type="button" variant="secondary" onClick={handleClear}>
                Clear
              </Button>
            </form>
          </div>
          <p className="mt-3 text-xs text-slate-400">{authStatus}</p>
          <nav className="mt-4 flex flex-wrap gap-2">
            {navItems.map((item) => (
              <NavLink
                key={item.to}
                className={({ isActive }) =>
                  [
                    "rounded-md px-3 py-1.5 text-sm transition",
                    isActive
                      ? "bg-sky-500 font-medium text-slate-950"
                      : "bg-slate-800 text-slate-200 hover:bg-slate-700",
                  ].join(" ")
                }
                to={item.to}
              >
                {item.label}
              </NavLink>
            ))}
          </nav>
        </header>
        <main>
          <Outlet />
        </main>
      </div>
    </div>
  );
};
