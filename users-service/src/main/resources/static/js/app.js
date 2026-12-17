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

function money(value) {
    if (value === null || value === undefined) {
        return "—";
    }
    return new Intl.NumberFormat("ru-RU", {style: "currency", currency: "RUB"}).format(value);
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

function renderNav(active) {
    const nav = document.getElementById("nav");
    if (!nav) {
        return;
    }
    const links = [
        ["operations.html", "Операции"],
        ["categories.html", "Категории"],
        ["analytics.html", "Аналитика"],
        ["profile.html", "Профиль"]
    ];
    let html = "";
    for (let i = 0; i < links.length; i++) {
        const href = links[i][0];
        const title = links[i][1];
        const cls = href === active ? "active" : "";
        html += '<a class="' + cls + '" href="/' + href + '">' + title + "</a>";
    }
    html += '<a href="#" id="logout-link">Выйти</a>';
    nav.innerHTML = html;
    document.getElementById("logout-link").addEventListener("click", function (event) {
        event.preventDefault();
        logout();
    });
}
