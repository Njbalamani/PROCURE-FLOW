import { useState, type FormEvent } from "react";
import { api, ApiError } from "../api";
import { useAuth } from "../auth";
import { AsyncState, Panel, StatusBadge, useFetch } from "../components/ui";
import type { Invoice, Page } from "../types";

const createRoles = new Set(["SUPER_ADMIN", "FINANCE_OFFICER", "VENDOR"]);
const financeRoles = new Set(["SUPER_ADMIN", "FINANCE_OFFICER"]);

function nextStatuses(status: string) {
  if (status === "SUBMITTED") return ["VERIFIED", "REJECTED"];
  if (status === "VERIFIED") return ["APPROVED", "REJECTED"];
  return [];
}

export function Invoices() {
  const { session } = useAuth();
  const { data, loading, error, reload } = useFetch<Page<Invoice>>("/api/invoices?size=50");
  const [showForm, setShowForm] = useState(false);
  const [paying, setPaying] = useState<Invoice | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);
  const canCreate = session ? createRoles.has(session.role) : false;
  const canFinance = session ? financeRoles.has(session.role) : false;

  async function setStatus(invoice: Invoice, status: string) {
    setActionError(null);
    try {
      await api.patch(`/api/invoices/${invoice.id}/status`, { status });
      reload();
    } catch (err) {
      setActionError(err instanceof ApiError ? err.message : "Status change failed");
    }
  }

  return (
    <>
      <Panel
        title="Invoices"
        actions={canCreate ? <button onClick={() => setShowForm((v) => !v)}>{showForm ? "Close" : "New invoice"}</button> : null}
      >
        {showForm && <InvoiceForm onCreated={() => { setShowForm(false); reload(); }} />}
        <AsyncState loading={loading} error={error} empty={data?.content.length === 0}>
          <table>
            <thead>
              <tr>
                <th>Invoice</th>
                <th>PO</th>
                <th>Vendor</th>
                <th>Amount</th>
                <th>Due</th>
                <th>Status</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {data?.content.map((invoice) => (
                <tr key={invoice.id}>
                  <td className="mono">{invoice.invoiceNumber}</td>
                  <td>{invoice.purchaseOrderId}</td>
                  <td>{invoice.vendorId}</td>
                  <td>{Number(invoice.amount).toLocaleString()}</td>
                  <td>{invoice.dueDate ?? ""}</td>
                  <td>
                    <StatusBadge status={invoice.status} />
                  </td>
                  <td className="actions">
                    {canFinance && (
                      <>
                        {nextStatuses(invoice.status).map((status) => (
                          <button key={status} onClick={() => setStatus(invoice, status)}>
                            {status}
                          </button>
                        ))}
                        {(invoice.status === "APPROVED" || invoice.status === "PARTIALLY_PAID") && (
                          <button onClick={() => setPaying(invoice)}>Pay</button>
                        )}
                      </>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </AsyncState>
        {actionError && <p className="error">{actionError}</p>}
      </Panel>
      {paying && (
        <Panel title={`Record payment · ${paying.invoiceNumber}`} actions={<button onClick={() => setPaying(null)}>Close</button>}>
          <PaymentForm
            invoice={paying}
            onPaid={() => {
              setPaying(null);
              reload();
            }}
          />
        </Panel>
      )}
    </>
  );
}

function InvoiceForm({ onCreated }: { onCreated: () => void }) {
  const [invoiceNumber, setInvoiceNumber] = useState("");
  const [purchaseOrderId, setPurchaseOrderId] = useState("");
  const [vendorId, setVendorId] = useState("");
  const [amount, setAmount] = useState(0);
  const [error, setError] = useState<string | null>(null);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    try {
      await api.post<Invoice>("/api/invoices", {
        invoiceNumber,
        purchaseOrderId: Number(purchaseOrderId),
        vendorId: Number(vendorId),
        amount,
        invoiceDate: new Date().toISOString().slice(0, 10),
        dueDate: null,
      });
      onCreated();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not create invoice");
    }
  }

  return (
    <form className="inline-form" onSubmit={submit}>
      <input placeholder="Invoice number" value={invoiceNumber} onChange={(e) => setInvoiceNumber(e.target.value)} required />
      <input placeholder="Purchase order ID" value={purchaseOrderId} onChange={(e) => setPurchaseOrderId(e.target.value)} required />
      <input placeholder="Vendor ID" value={vendorId} onChange={(e) => setVendorId(e.target.value)} required />
      <input
        type="number"
        min={0}
        step="0.01"
        value={amount}
        onChange={(e) => setAmount(Number(e.target.value))}
        required
      />
      <button type="submit">Create</button>
      {error && <p className="error full">{error}</p>}
    </form>
  );
}

function PaymentForm({ invoice, onPaid }: { invoice: Invoice; onPaid: () => void }) {
  const [amount, setAmount] = useState(Number(invoice.amount));
  const [method, setMethod] = useState("BANK_TRANSFER");
  const [referenceNo, setReferenceNo] = useState("");
  const [error, setError] = useState<string | null>(null);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    try {
      await api.post(`/api/invoices/${invoice.id}/payments`, {
        amount,
        paymentDate: new Date().toISOString().slice(0, 10),
        method,
        referenceNo,
      });
      onPaid();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Payment failed");
    }
  }

  return (
    <form className="inline-form" onSubmit={submit}>
      <input type="number" min={0.01} step="0.01" value={amount} onChange={(e) => setAmount(Number(e.target.value))} required />
      <input placeholder="Method" value={method} onChange={(e) => setMethod(e.target.value)} required />
      <input placeholder="Reference" value={referenceNo} onChange={(e) => setReferenceNo(e.target.value)} required />
      <button type="submit">Record payment</button>
      {error && <p className="error full">{error}</p>}
    </form>
  );
}
