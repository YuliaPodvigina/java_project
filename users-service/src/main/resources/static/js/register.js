document.getElementById("register-form").addEventListener("submit", async function (event) {
    event.preventDefault();
    showError("error", "");
    const response = await api("/api/auth/register", {
        method: "POST",
        body: JSON.stringify({
            displayName: document.getElementById("displayName").value,
            login: document.getElementById("login").value,
            password: document.getElementById("password").value
        })
    });
    if (response.ok) {
        window.location.href = "/operations.html";
        return;
    }
    const body = await readJson(response);
    showError("error", body && body.error ? body.error : "Не удалось зарегистрироваться");
});
