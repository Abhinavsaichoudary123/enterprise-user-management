import { Link, useNavigate } from "react-router-dom";
import { logoutLocal } from "../lib/auth";

export default function Layout({ children }: { children: React.ReactNode }) {
  const nav = useNavigate();
  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-white border-b">
        <div className="max-w-5xl mx-auto px-4 py-3 flex items-center justify-between">
          <div className="font-semibold">Enterprise User Management</div>
          <nav className="flex gap-4 text-sm">
            <Link className="hover:underline" to="/users">Users</Link>
            <Link className="hover:underline" to="/audit">Audit</Link>
            <button
              className="text-red-600 hover:underline"
              onClick={() => { logoutLocal(); nav("/login"); }}
            >
              Logout
            </button>
          </nav>
        </div>
      </header>
      <main className="max-w-5xl mx-auto p-4">{children}</main>
    </div>
  );
}
