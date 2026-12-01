window.addEventListener("load", () => {
    SwaggerUIBundle({
        url: "/v3/api-docs",
        dom_id: "#swagger-ui",
        presets: [SwaggerUIBundle.presets.apis, SwaggerUIStandalonePreset],
        layout: "StandaloneLayout",
        requestInterceptor: async request => {
            const url = new URL(request.url, window.location.href);
            const method = (request.method || "GET").toUpperCase();
            if (url.origin !== window.location.origin || !url.pathname.startsWith("/api/") ||
                    ["GET", "HEAD", "OPTIONS", "TRACE"].includes(method)) {
                return request;
            }

            const response = await fetch("/api/auth/csrf", { credentials: "same-origin" });
            if (!response.ok) {
                throw new Error("Could not obtain a CSRF token.");
            }
            const csrf = await response.json();
            request.headers = request.headers || {};
            request.headers[csrf.headerName] = csrf.token;
            return request;
        }
    });
});