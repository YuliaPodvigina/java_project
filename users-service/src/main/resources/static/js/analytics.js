async function loadStats() {
    showError("stats-error", "");
    const from = document.getElementById("from").value;
    const to = document.getElementById("to").value;
    const params = new URLSearchParams();
    if (from) {
        params.set("from", from);
    }
    if (to) {
        params.set("to", to);
    }
    const response = await api("/api/stats?" + params.toString());
    if (!response.ok) {
        showError("stats-error", "Ошибка загрузки статистики");
        return;
    }
    const stats = await readJson(response);
    document.getElementById("stats").innerHTML =
        '<div class="stat">Доходы<b>' + stats.incomeTotal + "</b></div>" +
        '<div class="stat">Расходы<b>' + stats.expenseTotal + "</b></div>" +
        '<div class="stat">Баланс<b>' + stats.balance + "</b></div>";
    const tbody = document.getElementById("category-stats");
    tbody.innerHTML = "";
    for (let i = 0; i < stats.byCategory.length; i++) {
        const row = stats.byCategory[i];
        const tr = document.createElement("tr");
        tr.innerHTML = "<td>" + row.categoryName + "</td><td>" + row.expenseTotal + "</td>";
        tbody.appendChild(tr);
    }
}

async function loadRemaining() {
    const year = document.getElementById("year").value;
    const month = document.getElementById("month").value;
    const response = await api("/api/budgets/remaining?year=" + year + "&month=" + month);
    if (!response.ok) {
        return;
    }
    const data = await readJson(response);
    const remaining = data.remaining === null || data.remaining === undefined ? "—" : data.remaining;
    document.getElementById("budget-stats").innerHTML =
        '<div class="stat">Бюджет<b>' + data.budget + "</b></div>" +
        '<div class="stat">Потрачено<b>' + data.expenses + "</b></div>" +
        '<div class="stat">Остаток<b>' + remaining + "</b></div>";
}

document.getElementById("stats-button").addEventListener("click", loadStats);
document.getElementById("budget-button").addEventListener("click", async function () {
    showError("budget-error", "");
    document.getElementById("budget-status").textContent = "";
    const response = await api("/api/budgets", {
        method: "PUT",
        body: JSON.stringify({
            year: Number(document.getElementById("year").value),
            month: Number(document.getElementById("month").value),
            amount: document.getElementById("amount").value
        })
    });
    if (!response.ok) {
        const payload = await readJson(response);
        showError("budget-error", payload && payload.error ? payload.error : "Не удалось сохранить бюджет");
        return;
    }
    document.getElementById("budget-status").textContent = "Бюджет сохранён";
    await loadRemaining();
});

async function start() {
    await loadStats();
}

start();
