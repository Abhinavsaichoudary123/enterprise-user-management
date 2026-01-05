import { useEffect, useMemo, useState } from "react";
import Layout from "../components/Layout";
import { api } from "../lib/api";

type User = {
  id: number;
  email: string;
  fullName: string;
  enabled: boolean;
  roles: string[];
};

export default function Users() {
  const [q, setQ] = useState("");
  const [page, setPage] = useState(0);
  const [data, setData] = useState<{ content: User[]; totalPages: number } | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const params = useMemo(() => ({ q: q || undefined, page, size: 10 }), [q, page]);

  async function load() {
    setErr(null);
    try {
      const res = await api.get("/api/admin/users", { params });
      setData(res.data);
    } catch (e: any) {
      setErr(e?.response?.data?.message ?? "Failed to load users");
    }
  }

  useEffect(() => { load(); }, [params.q, params.page]);

  return (
    <Layout>
      <div className="flex items-center justify-between mb-3">
        <h2 className="text-lg font-semibold">Users</h2>
        <button
          className="text-sm bg-black text-white px-3 py-2 rounded-lg"
          onClick={async () => {
            const email = prompt("Email?");
            if (!email) return;
            const fullName = prompt("Full name?") ?? "";
            const tempPassword = prompt("Temp password?") ?? "Temp@12345";
            const roles = (prompt("Roles (comma): ADMIN,MANAGER,USER") ?? "USER")
              .split(",").map(s => s.trim()).filter(Boolean);
            await api.post("/api/admin/users", { email, fullName, tempPassword, roles, enabled: true });
            await load();
          }}
        >
          + Create
        </button>
      </div>

      <div className="flex gap-2 mb-3">
        <input
          className="border rounded-lg px-3 py-2 w-full"
          placeholder="Search by email or name..."
          value={q}
          onChange={(e) => { setQ(e.target.value); setPage(0); }}
        />
        <button className="border rounded-lg px-3 py-2" onClick={load}>Search</button>
      </div>

      {err && <div className="text-sm text-red-600 mb-3">{err}</div>}

      <div className="bg-white border rounded-xl overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-gray-100">
            <tr>
              <th className="text-left p-3">Email</th>
              <th className="text-left p-3">Name</th>
              <th className="text-left p-3">Roles</th>
              <th className="text-left p-3">Status</th>
              <th className="text-right p-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            {data?.content?.map(u => (
              <tr key={u.id} className="border-t">
                <td className="p-3">{u.email}</td>
                <td className="p-3">{u.fullName}</td>
                <td className="p-3">{u.roles.join(", ")}</td>
                <td className="p-3">{u.enabled ? "Enabled" : "Disabled"}</td>
                <td className="p-3 text-right">
                  <button
                    className="text-xs border rounded px-2 py-1 mr-2"
                    onClick={async () => {
                      const enabled = !u.enabled;
                      await api.put(`/api/admin/users/${u.id}/status`, { enabled });
                      await load();
                    }}
                  >
                    {u.enabled ? "Disable" : "Enable"}
                  </button>
                  <button
                    className="text-xs border rounded px-2 py-1"
                    onClick={async () => {
                      const newPassword = prompt("New password?", "NewPass@12345");
                      if (!newPassword) return;
                      await api.post(`/api/admin/users/${u.id}/reset-password`, { newPassword });
                      alert("Password reset.");
                    }}
                  >
                    Reset PW
                  </button>
                </td>
              </tr>
            ))}
            {!data?.content?.length && (
              <tr><td className="p-3 text-gray-500" colSpan={5}>No users.</td></tr>
            )}
          </tbody>
        </table>
      </div>

      <div className="flex items-center justify-between mt-3 text-sm">
        <div>Page {page + 1} / {data?.totalPages ?? 1}</div>
        <div className="flex gap-2">
          <button className="border rounded px-2 py-1" disabled={page <= 0} onClick={() => setPage(p => Math.max(0, p - 1))}>Prev</button>
          <button className="border rounded px-2 py-1" disabled={!data || page >= data.totalPages - 1} onClick={() => setPage(p => p + 1)}>Next</button>
        </div>
      </div>
    </Layout>
  );
}
