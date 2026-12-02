import { useState, type FormEvent } from "react";
import { api, ApiError } from "../api";
import { useAuth } from "../auth";
import { AsyncState, Panel, StatusBadge, useFetch } from "../components/ui";
import type { Page, PurchaseOrder } from "../types";

const managers = new Set(["SUPER_ADMIN", "PROCUREMENT_MANAGER"]);

export function Orders() {
  const { session } = useAuth();
  const { data, loading, error, reload } = useFetch<Page<PurchaseOrder>>("/api/purchase-orders?size=50");
  const [showForm, setShowForm] = useState(false);
  const [actionError, setActionError] = useState<string | null>(null);
  const canManage = session ? managers.has(session.role) : false;

  async function setStatus(order: PurchaseOrder, status: string) {
    setActionError(null);
    try {
      await api.patch(`/api/purchase-orders/${order.id}/status`, { status });
      reload();
    } catch (err) {
      setActionError(err instanceof ApiError ? err.message : "Status change failed");
    }
  }

  return (
    <Panel
      title="Purchase orders"
      actions={canManage ? <button onClick={() => setShowForm((v) => !v)}>{showForm ? "Close" : "New order"}</button> : null}
    >
      {showForm && <OrderForm onCreated={() => { setShowForm(false); reload(); }} />}
      <AsyncState loading={loading} error={error} empty={data?.content.length === 0}>
        <table>
          <thead>
            <tr>
              <th>PO</th>
              <th>Requisition</th>
              <th>Vendor</th>
              <th>Status</th>
              <th>Total</th>
              <th>Items</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {data?.content.map((order) => (
              <tr key={order.id}>
                <td className="mono">{order.poNumber}</td>
                <td>{order.requisitionId}</td>
                <td>{order.vendorId}</td>
                <td>
                  <StatusBadge status={order.status} />
                </td>
                <td>{Number(order.totalAmount).toLocaleString()}</td>
                <td>{order.items.length}</td>
                <td>
                  {canManage && (
                    <select value={order.status} onChange={(e) => setStatus(order, e.target.value)}>
                      {["DRAFT", "ISSUED", "ACKNOWLEDGED", "IN_DELIVERY", "DELIVERED", "CANCELLED"].map((s) => (
                        <option key={s} value={s}>
                          {s.replaceAll("_", " ")}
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

function OrderForm({ onCreated }: { onCreated: () => void }) {
  const [requisitionId, setRequisitionId] = useState("");
  const [vendorId, setVendorId] = useState("");
  const [itemName, setItemName] = useState("");
  const [quantity, setQuantity] = useState(1);
  const [unitPrice, setUnitPrice] = useState(0);
  const [taxRate, setTaxRate] = useState(0.18);
  const [error, setError] = useState<string | null>(null);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    try {
      await api.post<PurchaseOrder>("/api/purchase-orders", {
        requisitionId: Number(requisitionId),
        vendorId: Number(vendorId),
        expectedDeliveryDate: null,
        taxRate,
        items: [{ itemName, quantity, unitPrice }],
      });
      onCreated();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not create order");
    }
  }

  return (
    <form className="inline-form" onSubmit={submit}>
      <input placeholder="Requisition ID" value={requisitionId} onChange={(e) => setRequisitionId(e.target.value)} required />
      <input placeholder="Vendor ID" value={vendorId} onChange={(e) => setVendorId(e.target.value)} required />
      <input placeholder="Item" value={itemName} onChange={(e) => setItemName(e.target.value)} required />
      <input type="number" min={1} value={quantity} onChange={(e) => setQuantity(Number(e.target.value))} required />
      <input
        type="number"
        min={0}
        step="0.01"
        value={unitPrice}
        onChange={(e) => setUnitPrice(Number(e.target.value))}
        required
      />
      <input
        type="number"
        min={0}
        max={1}
        step="0.01"
        value={taxRate}
        onChange={(e) => setTaxRate(Number(e.target.value))}
        required
      />
      <button type="submit">Create</button>
      {error && <p className="error full">{error}</p>}
    </form>
  );
}
