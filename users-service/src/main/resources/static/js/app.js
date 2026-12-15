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

function showError(id, message) {
    const node = document.getElementById(id);
    if (node) {
        node.textContent = message || "";
    }
}
