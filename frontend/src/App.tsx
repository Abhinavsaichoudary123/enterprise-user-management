import { Navigate, Route, Routes } from "react-router-dom";
import Login from "./pages/Login";
import Users from "./pages/Users";
import Audit from "./pages/Audit";

function requireAuth(element: JSX.Element) {
  const token = localStorage.getItem("accessToken");
  if (!token) return <Navigate to="/login" replace />;
  return element;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/users" element={requireAuth(<Users />)} />
      <Route path="/audit" element={requireAuth(<Audit />)} />
      <Route path="/" element={<Navigate to="/users" replace />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
