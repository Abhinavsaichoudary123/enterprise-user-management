import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { login } from "../lib/auth";

export default function Login() {
  const nav = useNavigate();
  const [email, setEmail] = useState("admin@local.test");
  const [password, setPassword] = useState("Admin@12345");
  const [err, setErr] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function onSubmit(e: React.FormEvent) {
    e.preventDefault();
    setErr(null);
    setLoading(true);
    try {
      await login(email, password);
      nav("/users");
    } catch (e: any) {
      setErr(e?.response?.data?.message ?? "Login failed");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50 p-4">
      <form onSubmit={onSubmit} className="w-full max-w-sm bg-white border rounded-xl p-6 shadow-sm">
        <h1 className="text-xl font-semibold mb-1">Sign in</h1>
        <p className="text-sm text-gray-600 mb-5">Use the seeded admin account to start.</p>

        <label className="block text-sm mb-1">Email</label>
        <input className="w-full border rounded-lg px-3 py-2 mb-3" value={email} onChange={(e) => setEmail(e.target.value)} />

        <label className="block text-sm mb-1">Password</label>
        <input type="password" className="w-full border rounded-lg px-3 py-2 mb-3" value={password} onChange={(e) => setPassword(e.target.value)} />

        {err && <div className="text-sm text-red-600 mb-3">{err}</div>}

        <button disabled={loading} className="w-full bg-black text-white rounded-lg py-2">
          {loading ? "Signing in..." : "Login"}
        </button>

        <div className="text-xs text-gray-500 mt-4">
          Default: admin@local.test / Admin@12345
        </div>
      </form>
    </div>
  );
}
