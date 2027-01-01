const BACKEND = "https://rechnungpilot-qr-invoice-manager.onrender.com";

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (url.pathname.startsWith("/api/")) {
      const headers = new Headers(request.headers);
      headers.delete("origin");
      headers.delete("referer");
      return fetch(BACKEND + url.pathname + url.search, {
        method: request.method,
        headers,
        body: ["GET", "HEAD"].includes(request.method) ? undefined : request.body,
        redirect: "manual",
      });
    }
    return env.ASSETS.fetch(request);
  },
};
