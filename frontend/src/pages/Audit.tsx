import { useEffect, useMemo, useState } from "react";
import Layout from "../components/Layout";
import { api } from "../lib/api";

type Audit = {
  id: number;
  action: string;
  actorEmail: string;
  targetEmail?: string;
  message?: string;
  createdAt: string;
};

export default function Audit() {
  const [q, setQ] = useState("");
  const [page, setPage] = useState(0);
  const [data, setData] = useState<{ content: Audit[]; totalPages: number } | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const params = useMemo(() => ({ q: q || undefined, page, size: 10 }), [q, page]);

  async function load() {
    setErr(null);
    try {
      const res = await api.get("/api/admin/audit", { params });
      setData(res.data);
    } catch (e: any) {
      setErr(e?.response?.data?.message ?? "Failed to load audit logs");
    }
  }

  useEffect(() => { load(); }, [params.q, params.page]);

  return (
    <Layout>
      <div className="flex items-center justify-between mb-3">
        <h2 className="text-lg font-semibold">Audit Logs</h2>
      </div>

      <div className="flex gap-2 mb-3">
        <input
          className="border rounded-lg px-3 py-2 w-full"
          placeholder="Search actor/target/message..."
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
              <th className="text-left p-3">Time</th>
              <th className="text-left p-3">Action</th>
              <th className="text-left p-3">Actor</th>
              <th className="text-left p-3">Target</th>
              <th className="text-left p-3">Message</th>
            </tr>
          </thead>
          <tbody>
            {data?.content?.map(a => (
              <tr key={a.id} className="border-t">
                <td className="p-3">{new Date(a.createdAt).toLocaleString()}</td>
                <td className="p-3">{a.action}</td>
                <td className="p-3">{a.actorEmail}</td>
                <td className="p-3">{a.targetEmail ?? "-"}</td>
                <td className="p-3">{a.message ?? "-"}</td>
              </tr>
            ))}
            {!data?.content?.length && (
              <tr><td className="p-3 text-gray-500" colSpan={5}>No logs.</td></tr>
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
