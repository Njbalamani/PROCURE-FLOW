import { useState, type FormEvent } from "react";
import { api, ApiError } from "../api";
import { useAuth } from "../auth";
import { AsyncState, Panel, StatusBadge, useFetch } from "../components/ui";
import type { Page, Vendor } from "../types";

const managers = new Set(["SUPER_ADMIN", "PROCUREMENT_MANAGER"]);

export function Vendors() {
  const { session } = useAuth();
  const { data, loading, error, reload } = useFetch<Page<Vendor>>("/api/vendors?size=50");
  const [showForm, setShowForm] = useState(false);
  const [actionError, setActionError] = useState<string | null>(null);
  const canManage = session ? managers.has(session.role) : false;

  async function toggle(vendor: Vendor) {
    setActionError(null);
    try {
      await api.patch(`/api/vendors/${vendor.id}/status`, {
        status: vendor.status === "ACTIVE" ? "SUSPENDED" : "ACTIVE",
      });
      reload();
    } catch (err) {
      setActionError(err instanceof ApiError ? err.message : "Status change failed");
    }
  }

  return (
    <>
      <Panel
        title="Vendors"
        actions={canManage ? <button onClick={() => setShowForm((v) => !v)}>{showForm ? "Close" : "New vendor"}</button> : null}
      >
        {showForm && <VendorForm onCreated={() => { setShowForm(false); reload(); }} />}
        <AsyncState loading={loading} error={error} empty={data?.content.length === 0}>
          <table>
            <thead>
              <tr>
                <th>Company</th>
                <th>Contact</th>
                <th>Email</th>
                <th>Category</th>
                <th>Rating</th>
                <th>Status</th>
                <th>Tax ID</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {data?.content.map((vendor) => (
                <tr key={vendor.id}>
                  <td>{vendor.companyName}</td>
                  <td>{vendor.contactPerson}</td>
                  <td>{vendor.email}</td>
                  <td>{vendor.category ?? ""}</td>
                  <td>{vendor.rating ?? ""}</td>
                  <td>
                    <StatusBadge status={vendor.status} />
                  </td>
                  <td>{vendor.taxId ?? "hidden"}</td>
                  <td>
                    {canManage && (
                      <button onClick={() => toggle(vendor)}>
                        {vendor.status === "ACTIVE" ? "Suspend" : "Activate"}
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </AsyncState>
        {actionError && <p className="error">{actionError}</p>}
      </Panel>
    </>
  );
}

function VendorForm({ onCreated }: { onCreated: () => void }) {
  const [companyName, setCompanyName] = useState("");
  const [contactPerson, setContactPerson] = useState("");
  const [email, setEmail] = useState("");
  const [category, setCategory] = useState("");
  const [error, setError] = useState<string | null>(null);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    try {
      await api.post<Vendor>("/api/vendors", {
        companyName,
        contactPerson,
        email,
        category,
        phone: "",
        address: "",
        taxId: "",
        bankDetails: "",
        rating: 0,
      });
      onCreated();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not create vendor");
    }
  }

  return (
    <form className="inline-form" onSubmit={submit}>
      <input placeholder="Company" value={companyName} onChange={(e) => setCompanyName(e.target.value)} required />
      <input placeholder="Contact" value={contactPerson} onChange={(e) => setContactPerson(e.target.value)} required />
      <input placeholder="Email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
      <input placeholder="Category" value={category} onChange={(e) => setCategory(e.target.value)} />
      <button type="submit">Create</button>
      {error && <p className="error full">{error}</p>}
    </form>
  );
}
