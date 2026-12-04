const BASE_URL = "http://localhost:9090/api/v1";

export function getSavedAuth() {
  const raw = localStorage.getItem("medslot_auth");
  return raw ? JSON.parse(raw) : null;
}

export function saveAuth(authData) {
  localStorage.setItem("medslot_auth", JSON.stringify(authData));
}

export function clearAuth() {
  localStorage.removeItem("medslot_auth");
}

export async function apiRequest(path, { method = "GET", body = null } = {}) {
  const auth = getSavedAuth();
  const headers = { "Content-Type": "application/json" };

  if (auth?.token) {
    headers.Authorization = `Bearer ${auth.token}`;
  }

  const response = await fetch(`${BASE_URL}${path}`, {
    method,
    headers,
    body: body ? JSON.stringify(body) : null,
  });

  const data = await response.json().catch(() => null);

  if (!response.ok) {
    const detail = data?.fieldErrors
      ? Object.values(data.fieldErrors).join(", ")
      : data?.message;
    throw new Error(detail || `Request failed (${response.status})`);
  }

  return data;
}