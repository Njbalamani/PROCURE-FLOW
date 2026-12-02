import { useAuth } from "../auth";
import { AsyncState, Panel, useFetch } from "../components/ui";
import type { AnalyticsSummary } from "../types";

const privileged = new Set(["SUPER_ADMIN", "PROCUREMENT_MANAGER", "FINANCE_OFFICER"]);

export function Dashboard() {
  const { session } = useAuth();
  const allowed = session ? privileged.has(session.role) : false;
  const { data, loading, error } = useFetch<AnalyticsSummary>(
    allowed ? "/api/analytics/summary" : null,
  );

  if (!allowed) {
    return (
      <Panel title="Welcome">
        <p>
          Signed in as <strong>{session?.fullName}</strong> ({session?.role.replaceAll("_", " ")}).
        </p>
        <p className="muted">Use the navigation to open requisitions, vendors, orders, invoices and contracts.</p>
      </Panel>
    );
  }

  return (
    <Panel title="Dashboard">
      <AsyncState loading={loading} error={error}>
        {data && (
          <div className="stat-grid">
            <Stat label="Requisitions" value={data.requisitions} />
            <Stat label="Purchase orders" value={data.purchaseOrders} />
            <Stat label="Invoices" value={data.invoices} />
            <Stat label="Vendors" value={data.vendors} />
            <Stat label="Committed spend" value={Number(data.totalSpend).toLocaleString()} />
          </div>
        )}
      </AsyncState>
    </Panel>
  );
}

function Stat({ label, value }: { label: string; value: number | string }) {
  return (
    <div className="stat">
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}
