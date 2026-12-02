import { useState, type FormEvent } from "react";
import { api, ApiError } from "../api";
import { useAuth } from "../auth";
import { AsyncState, Panel, StatusBadge, useFetch } from "../components/ui";
import type { Approval, Page, Requisition } from "../types";

const canCreate = new Set(["SUPER_ADMIN", "EMPLOYEE", "DEPARTMENT_MANAGER"]);

export function Requisitions() {
  const { session } = useAuth();
  const { data, loading, error, reload } = useFetch<Page<Requisition>>("/api/requisitions?size=50");
  const [selected, setSelected] = useState<Requisition | null>(null);
  const [showForm, setShowForm] = useState(false);

  return (
    <>
      <Panel
        title="Requisitions"
        actions={
          session && canCreate.has(session.role) ? (
            <button onClick={() => setShowForm((v) => !v)}>{showForm ? "Close" : "New requisition"}</button>
          ) : null
        }
      >
        {showForm && (
          <RequisitionForm
            onCreated={() => {
              setShowForm(false);
              reload();
            }}
          />
        )}
        <AsyncState loading={loading} error={error} empty={data?.content.length === 0}>
          <table>
            <thead>
              <tr>
                <th>Number</th>
                <th>Title</th>
                <th>Department</th>
                <th>Requested by</th>
                <th>Status</th>
                <th>Estimated</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {data?.content.map((req) => (
                <tr key={req.id}>
                  <td className="mono">{req.requisitionNumber}</td>
                  <td>{req.title}</td>
                  <td>{req.department}</td>
                  <td>{req.requestedBy}</td>
                  <td>
                    <StatusBadge status={req.status} />
                  </td>
                  <td>{Number(req.totalEstimatedCost).toLocaleString()}</td>
                  <td>
                    <button className="link" onClick={() => setSelected(req)}>
                      Approvals
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </AsyncState>
      </Panel>
      {selected && (
        <ApprovalPanel
          requisition={selected}
          onClose={() => setSelected(null)}
          onDecided={() => {
            reload();
          }}
        />
      )}
    </>
  );
}

function RequisitionForm({ onCreated }: { onCreated: () => void }) {
  const { session } = useAuth();
  const [title, setTitle] = useState("");
  const [department, setDepartment] = useState("IT");
  const [itemName, setItemName] = useState("");
  const [quantity, setQuantity] = useState(1);
  const [unitCost, setUnitCost] = useState(0);
  const [error, setError] = useState<string | null>(null);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    try {
      await api.post<Requisition>("/api/requisitions", {
        title,
        description: "",
        department,
        items: [{ itemName, specification: "", quantity, estimatedUnitCost: unitCost }],
      });
      if (!session) return;
      onCreated();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not create requisition");
    }
  }

  return (
    <form className="inline-form" onSubmit={submit}>
      <input placeholder="Title" value={title} onChange={(e) => setTitle(e.target.value)} required />
      <input placeholder="Department" value={department} onChange={(e) => setDepartment(e.target.value)} required />
      <input placeholder="Item" value={itemName} onChange={(e) => setItemName(e.target.value)} required />
      <input
        type="number"
        min={1}
        value={quantity}
        onChange={(e) => setQuantity(Number(e.target.value))}
        required
      />
      <input
        type="number"
        min={0}
        step="0.01"
        value={unitCost}
        onChange={(e) => setUnitCost(Number(e.target.value))}
        required
      />
      <button type="submit">Create</button>
      {error && <p className="error full">{error}</p>}
    </form>
  );
}

function ApprovalPanel({
  requisition,
  onClose,
  onDecided,
}: {
  requisition: Requisition;
  onClose: () => void;
  onDecided: () => void;
}) {
  const { session } = useAuth();
  const { data, loading, error, reload } = useFetch<Approval[]>(
    `/api/approvals/requisition/${requisition.id}`,
  );
  const [actionError, setActionError] = useState<string | null>(null);

  async function decide(id: number, decision: "APPROVE" | "REJECT") {
    setActionError(null);
    try {
      await api.post(`/api/approvals/${id}/decision`, { decision, comment: "" });
      reload();
      onDecided();
    } catch (err) {
      setActionError(err instanceof ApiError ? err.message : "Decision failed");
    }
  }

  return (
    <Panel title={`Approval chain · ${requisition.requisitionNumber}`} actions={<button onClick={onClose}>Close</button>}>
      <AsyncState loading={loading} error={error} empty={data?.length === 0}>
        <table>
          <thead>
            <tr>
              <th>Level</th>
              <th>Approver</th>
              <th>Role</th>
              <th>Status</th>
              <th>Comment</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {data?.map((approval) => {
              const canDecide =
                approval.status === "PENDING" &&
                (session?.role === "SUPER_ADMIN" || session?.email === approval.approverEmail);
              return (
                <tr key={approval.id}>
                  <td>{approval.level}</td>
                  <td>{approval.approverEmail}</td>
                  <td>{approval.approverRole.replaceAll("_", " ")}</td>
                  <td>
                    <StatusBadge status={approval.status} />
                  </td>
                  <td>{approval.comment ?? ""}</td>
                  <td className="actions">
                    {canDecide && (
                      <>
                        <button onClick={() => decide(approval.id, "APPROVE")}>Approve</button>
                        <button className="danger" onClick={() => decide(approval.id, "REJECT")}>
                          Reject
                        </button>
                      </>
                    )}
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </AsyncState>
      {actionError && <p className="error">{actionError}</p>}
    </Panel>
  );
}
