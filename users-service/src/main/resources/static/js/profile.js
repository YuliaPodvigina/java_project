async function start() {
    const user = await requireAuth();
    if (!user) {
        return;
    }
    renderNav("profile.html");
    document.getElementById("login").value = user.login;
    document.getElementById("displayName").value = user.displayName;
}

document.getElementById("profile-form").addEventListener("submit", async function (event) {
    event.preventDefault();
    showError("error", "");
    document.getElementById("status").textContent = "";
    const body = {displayName: document.getElementById("displayName").value};
    const password = document.getElementById("password").value;
    if (password) {
        body.password = password;
    }
    const response = await api("/api/profile", {method: "PUT", body: JSON.stringify(body)});
    if (response.ok) {
        document.getElementById("status").textContent = "Сохранено";
        document.getElementById("password").value = "";
        return;
    }
    const payload = await readJson(response);
    showError("error", payload && payload.error ? payload.error : "Не удалось сохранить");
});

start();
