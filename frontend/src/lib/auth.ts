import { api, getRefreshToken, setTokens, clearTokens } from "./api";

export async function login(email: string, password: string) {
  const res = await api.post("/api/auth/login", { email, password });
  setTokens(res.data.accessToken, res.data.refreshToken);
  return res.data;
}

export async function refresh() {
  const rt = getRefreshToken();
  if (!rt) throw new Error("No refresh token");
  const res = await api.post("/api/auth/refresh", { refreshToken: rt });
  setTokens(res.data.accessToken, res.data.refreshToken);
  return res.data;
}

export function logoutLocal() {
  clearTokens();
}
