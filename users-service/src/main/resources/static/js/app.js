async function api(path, options = {}) {
    const headers = Object.assign({"Content-Type": "application/json"}, options.headers || {});
    const response = await fetch(path, Object.assign({credentials: "include", headers: headers}, options));
    return response;
}

async function readJson(response) {
    const text = await response.text();
    if (!text) {
        return null;
    }
    return JSON.parse(text);
}

async function requireAuth() {
    const response = await api("/api/auth/me");
    if (!response.ok) {
        window.location.href = "/login.html";
        return null;
    }
    return readJson(response);
}

function showError(id, message) {
    const node = document.getElementById(id);
    if (node) {
        node.textContent = message || "";
    }
}

async function logout() {
    await api("/api/auth/logout", {method: "POST"});
    window.location.href = "/login.html";
}
