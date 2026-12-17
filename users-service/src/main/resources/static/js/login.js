document.getElementById("login-form").addEventListener("submit", async function (event) {
    event.preventDefault();
    showError("error", "");
    const response = await api("/api/auth/login", {
        method: "POST",
        body: JSON.stringify({
            login: document.getElementById("login").value,
            password: document.getElementById("password").value
        })
    });
    if (response.ok) {
        window.location.href = "/operations.html";
        return;
    }
    const body = await readJson(response);
    showError("error", body && body.error ? body.error : "Не удалось войти");
});
