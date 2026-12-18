const StudyApi = (() => {
 const API_BASE_URL = window.STUDYMATE_API_URL || "/api";

 function getCookie(name) {
  const prefix = name + "=";
  const parts = document.cookie ? document.cookie.split(";") : [];
  for (const raw of parts) {
   const trimmed = raw.trim();
   if (trimmed.startsWith(prefix)) {
    return decodeURIComponent(trimmed.slice(prefix.length));
   }
  }
  return null;
 }

 async function apiRequest(path, options = {}) {
  const method = (options.method || "GET").toUpperCase();
  const headers = {
   "Content-Type": "application/json",
   ...(options.headers || {})
  };

  if (method !== "GET" && method !== "HEAD" && method !== "OPTIONS") {
   const csrfToken = getCookie("XSRF-TOKEN");
   if (csrfToken) {
    headers["X-XSRF-TOKEN"] = csrfToken;
   }
  }

  const response = await fetch(API_BASE_URL + path, {
   credentials: "same-origin",
   ...options,
   method,
   headers
  });

  if (response.status === 401 && !path.startsWith("/auth/login") && !path.startsWith("/auth/signup")) {
   location.href = "signin.jsp";
   throw new Error("Authentication required.");
  }

  if (response.status === 204) {
   return null;
  }

  const text = await response.text();
  let body = null;
  if (text) {
   try {
    body = JSON.parse(text);
   } catch (e) {
    body = null;
   }
  }

  if (!response.ok) {
   const err = new Error((body && body.message) || ("Request failed (" + response.status + ")"));
   err.status = response.status;
   err.fieldErrors = (body && body.fieldErrors) || {};
   throw err;
  }

  return body;
 }

 return {
  request: apiRequest,
  me: () => apiRequest("/auth/me"),
  signup: data => apiRequest("/auth/signup", { method: "POST", body: JSON.stringify(data) }),
  login: data => apiRequest("/auth/login", { method: "POST", body: JSON.stringify(data) }),
  logout: () => apiRequest("/auth/logout", { method: "POST" }),
  getPreferences: () => apiRequest("/me/preferences"),
  savePreferences: data => apiRequest("/me/preferences", { method: "PUT", body: JSON.stringify(data) }),
  getTechniques: () => apiRequest("/techniques"),
  getRecommendation: material => apiRequest("/recommendation?material=" + encodeURIComponent(material)),
  createGoal: data => apiRequest("/goals", { method: "POST", body: JSON.stringify(data) }),
  getActiveGoal: () => apiRequest("/goals/active"),
  getDashboard: () => apiRequest("/dashboard"),
  getTask: id => apiRequest("/tasks/" + encodeURIComponent(id)),
  completeTask: (id, data) => apiRequest("/tasks/" + encodeURIComponent(id) + "/complete", { method: "POST", body: JSON.stringify(data) }),
  createQuickSession: data => apiRequest("/sessions/quick", { method: "POST", body: JSON.stringify(data) }),
  getSessions: () => apiRequest("/sessions"),
  exportPdf: async data => {
   const csrfToken = getCookie("XSRF-TOKEN");
   const headers = { "Content-Type": "application/json" };
   if (csrfToken) headers["X-XSRF-TOKEN"] = csrfToken;
   const response = await fetch(API_BASE_URL + "/sessions/export-pdf", {
    method: "POST",
    credentials: "same-origin",
    headers,
    body: JSON.stringify(data)
   });
   if (response.status === 401) {
    location.href = "signin.jsp";
    throw new Error("Authentication required.");
   }
   if (!response.ok) throw new Error("PDF export failed (" + response.status + ")");
   return response.blob();
  },
  getProgress: () => apiRequest("/progress")
 };
})();
