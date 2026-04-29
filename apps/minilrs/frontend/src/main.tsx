import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { createBrowserRouter, Navigate, RouterProvider } from "react-router-dom";

import { App } from "@/App";
import { ApiProvider } from "@/lib/api-context";
import { CredentialsPage } from "@/pages/CredentialsPage";
import { DashboardPage } from "@/pages/DashboardPage";
import { StatementsPage } from "@/pages/StatementsPage";

import "@/index.css";

const router = createBrowserRouter([
  {
    path: "/",
    element: <App />,
    children: [
      { index: true, element: <DashboardPage /> },
      { path: "statements", element: <StatementsPage /> },
      { path: "credentials", element: <CredentialsPage /> },
      { path: "*", element: <Navigate replace to="/" /> },
    ],
  },
]);

const rootElement = document.getElementById("root");
if (!rootElement) {
  throw new Error("Root element #root was not found.");
}

createRoot(rootElement).render(
  <StrictMode>
    <ApiProvider>
      <RouterProvider router={router} />
    </ApiProvider>
  </StrictMode>,
);
