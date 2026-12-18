function currentMonthRange() {
    const now = new Date();
    const from = new Date(Date.UTC(now.getFullYear(), now.getMonth(), 1));
    const to = new Date(Date.UTC(now.getFullYear(), now.getMonth() + 1, 0));
    document.getElementById("from").valueAsDate = from;
    document.getElementById("to").valueAsDate = to;
    document.getElementById("year").value = now.getFullYear();
    document.getElementById("month").value = now.getMonth() + 1;
}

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
        showError("stats-error", "Не удалось загрузить статистику. Проверьте, что operations-service и analytics-service запущены.");
        return;
    }
    const stats = await readJson(response);
    document.getElementById("stats").innerHTML =
        '<div class="stat">Доходы<b class="income">' + money(stats.incomeTotal) + "</b></div>" +
        '<div class="stat">Расходы<b class="expense">' + money(stats.expenseTotal) + "</b></div>" +
        "<div class=\"stat\">Баланс<b>" + money(stats.balance) + "</b></div>" +
        "<div class=\"stat\">Операций<b>" + stats.operationCount + "</b></div>";
    const tbody = document.getElementById("category-stats");
    tbody.innerHTML = "";
    for (let i = 0; i < stats.byCategory.length; i++) {
        const row = stats.byCategory[i];
        const tr = document.createElement("tr");
        tr.innerHTML = "<td>" + row.categoryName + "</td><td class=\"expense\">" + money(row.expenseTotal) + "</td>";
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
    document.getElementById("budget-stats").innerHTML =
        "<div class=\"stat\">Бюджет<b>" + money(data.budget) + "</b></div>" +
        '<div class="stat">Потрачено<b class="expense">' + money(data.expenses) + "</b></div>" +
        "<div class=\"stat\">Остаток<b>" + money(data.remaining) + "</b></div>";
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
    const user = await requireAuth();
    if (!user) {
        return;
    }
    renderNav("analytics.html");
    currentMonthRange();
    await loadStats();
    const budgetResponse = await api(
        "/api/budgets?year=" + document.getElementById("year").value +
        "&month=" + document.getElementById("month").value
    );
    if (budgetResponse.ok) {
        const budget = await readJson(budgetResponse);
        if (budget.amount !== null) {
            document.getElementById("amount").value = budget.amount;
        }
    }
    await loadRemaining();
}

start();
