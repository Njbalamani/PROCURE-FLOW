import { useState } from "react";
import { useAuth } from "./auth";
import { Contracts } from "./pages/Contracts";
import { Dashboard } from "./pages/Dashboard";
import { Invoices } from "./pages/Invoices";
import { Login } from "./pages/Login";
import { Orders } from "./pages/Orders";
import { Requisitions } from "./pages/Requisitions";
import { Vendors } from "./pages/Vendors";

const tabs = ["Dashboard", "Requisitions", "Vendors", "Purchase Orders", "Invoices", "Contracts"] as const;
type Tab = (typeof tabs)[number];

export function App() {
  const { session, setSession } = useAuth();
  const [tab, setTab] = useState<Tab>("Dashboard");

  if (!session) return <Login />;

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">ProcureFlow</div>
        <nav>
          {tabs.map((item) => (
            <button key={item} className={item === tab ? "active" : ""} onClick={() => setTab(item)}>
              {item}
            </button>
          ))}
        </nav>
        <div className="account">
          <div className="account-name">{session.fullName}</div>
          <div className="account-role">{session.role.replaceAll("_", " ")}</div>
          <button className="link" onClick={() => setSession(null)}>
            Sign out
          </button>
        </div>
      </aside>
      <main className="content">
        {tab === "Dashboard" && <Dashboard />}
        {tab === "Requisitions" && <Requisitions />}
        {tab === "Vendors" && <Vendors />}
        {tab === "Purchase Orders" && <Orders />}
        {tab === "Invoices" && <Invoices />}
        {tab === "Contracts" && <Contracts />}
      </main>
    </div>
  );
}
