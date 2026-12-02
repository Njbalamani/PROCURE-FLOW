import { useState, type FormEvent } from "react";
import { api, ApiError } from "../api";
import { useAuth } from "../auth";
import { AsyncState, Panel, StatusBadge, useFetch } from "../components/ui";
import type { Contract, Page } from "../types";

const managers = new Set(["SUPER_ADMIN", "PROCUREMENT_MANAGER"]);

export function Contracts() {
  const { session } = useAuth();
  const { data, loading, error, reload } = useFetch<Page<Contract>>("/api/contracts?size=50");
  const [showForm, setShowForm] = useState(false);
  const [actionError, setActionError] = useState<string | null>(null);
  const canManage = session ? managers.has(session.role) : false;

  async function setStatus(contract: Contract, status: string) {
    setActionError(null);
    try {
      await api.patch(`/api/contracts/${contract.id}/status`, { status });
      reload();
    } catch (err) {
      setActionError(err instanceof ApiError ? err.message : "Status change failed");
    }
  }

  return (
    <Panel
      title="Contracts"
      actions={canManage ? <button onClick={() => setShowForm((v) => !v)}>{showForm ? "Close" : "New contract"}</button> : null}
    >
      {showForm && <ContractForm onCreated={() => { setShowForm(false); reload(); }} />}
      <AsyncState loading={loading} error={error} empty={data?.content.length === 0}>
        <table>
          <thead>
            <tr>
              <th>Contract</th>
              <th>Vendor</th>
              <th>Title</th>
              <th>Term</th>
              <th>Value</th>
              <th>Status</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {data?.content.map((contract) => (
              <tr key={contract.id}>
                <td className="mono">{contract.contractNumber}</td>
                <td>{contract.vendorId}</td>
                <td>{contract.title}</td>
                <td>
                  {contract.startDate} → {contract.endDate}
                </td>
                <td>{Number(contract.contractValue).toLocaleString()}</td>
                <td>
                  <StatusBadge status={contract.status} />
                </td>
                <td>
                  {canManage && (
                    <select value={contract.status} onChange={(e) => setStatus(contract, e.target.value)}>
                      {["DRAFT", "ACTIVE", "EXPIRED", "TERMINATED"].map((s) => (
                        <option key={s} value={s}>
                          {s}
                        </option>
                      ))}
                    </select>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </AsyncState>
      {actionError && <p className="error">{actionError}</p>}
    </Panel>
  );
}

function ContractForm({ onCreated }: { onCreated: () => void }) {
  const [vendorId, setVendorId] = useState("");
  const [title, setTitle] = useState("");
  const [startDate, setStartDate] = useState(new Date().toISOString().slice(0, 10));
  const [endDate, setEndDate] = useState("");
  const [contractValue, setContractValue] = useState(0);
  const [error, setError] = useState<string | null>(null);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    try {
      await api.post<Contract>("/api/contracts", {
        vendorId: Number(vendorId),
        title,
        terms: "",
        startDate,
        endDate,
        contractValue,
      });
      onCreated();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not create contract");
    }
  }

  return (
    <form className="inline-form" onSubmit={submit}>
      <input placeholder="Vendor ID" value={vendorId} onChange={(e) => setVendorId(e.target.value)} required />
      <input placeholder="Title" value={title} onChange={(e) => setTitle(e.target.value)} required />
      <input type="date" value={startDate} onChange={(e) => setStartDate(e.target.value)} required />
      <input type="date" value={endDate} onChange={(e) => setEndDate(e.target.value)} required />
      <input
        type="number"
        min={0}
        step="0.01"
        value={contractValue}
        onChange={(e) => setContractValue(Number(e.target.value))}
        required
      />
      <button type="submit">Create</button>
      {error && <p className="error full">{error}</p>}
    </form>
  );
}
