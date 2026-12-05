const API = import.meta.env.VITE_API_URL || "http://localhost:8080";

export async function api(path, options = {}) {
  const token = localStorage.getItem("token");
  const res = await fetch(API + path, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers,
    },
  });

  // expired or invalid token: back to the login page
  if (res.status === 401 && path !== "/api/auth/login") {
    localStorage.clear();
    window.location.reload();
  }
  if (res.status === 403) throw new Error("You don't have permission to do that");
  if (!res.ok) {
    let msg = `Request failed (${res.status})`;
    try {
      const body = await res.json();
      msg = body.error || (body.fields && Object.values(body.fields).join(", ")) || msg;
    } catch { /* no JSON body */ }
    throw new Error(msg);
  }
  if (res.status === 204) return null;
  return res.json();
}