let categories = [];

function fillCategorySelect(selectId, includeAll) {
    const select = document.getElementById(selectId);
    let html = includeAll ? '<option value="">Все</option>' : '<option value="">Без категории</option>';
    for (let i = 0; i < categories.length; i++) {
        html += '<option value="' + categories[i].id + '">' + categories[i].name + "</option>";
    }
    select.innerHTML = html;
}

async function loadCategories() {
    const response = await api("/api/categories");
    categories = response.ok ? await readJson(response) : [];
    fillCategorySelect("filter-category", true);
    fillCategorySelect("categoryId", false);
}

function queryFromFilters() {
    const params = new URLSearchParams();
    const type = document.getElementById("filter-type").value;
    const categoryId = document.getElementById("filter-category").value;
    const from = document.getElementById("filter-from").value;
    const to = document.getElementById("filter-to").value;
    if (type) {
        params.set("type", type);
    }
    if (categoryId) {
        params.set("categoryId", categoryId);
    }
    if (from) {
        params.set("from", from);
    }
    if (to) {
        params.set("to", to);
    }
    const query = params.toString();
    return query ? "/api/operations?" + query : "/api/operations";
}

async function loadOperations() {
    const response = await api(queryFromFilters());
    const rows = response.ok ? await readJson(response) : [];
    const tbody = document.getElementById("operations-table");
    tbody.innerHTML = "";
    for (let i = 0; i < rows.length; i++) {
        const item = rows[i];
        const typeClass = item.type === "INCOME" ? "income" : "expense";
        const typeLabel = item.type === "INCOME" ? "Доход" : "Расход";
        const tr = document.createElement("tr");
        tr.innerHTML =
            "<td>" + item.date + "</td>" +
            '<td class="' + typeClass + '">' + typeLabel + "</td>" +
            '<td class="' + typeClass + '">' + money(item.amount) + "</td>" +
            "<td>" + (item.categoryName || "—") + "</td>" +
            "<td>" + (item.comment || "") + "</td>" +
            '<td><button type="button" class="secondary edit-btn">Изменить</button> ' +
            '<button type="button" class="danger delete-btn">Удалить</button></td>';
        tr.querySelector(".edit-btn").addEventListener("click", function () {
            fillForm(item);
        });
        tr.querySelector(".delete-btn").addEventListener("click", function () {
            deleteOperation(item.id);
        });
        tbody.appendChild(tr);
    }
}

function fillForm(item) {
    document.getElementById("form-title").textContent = "Редактирование";
    document.getElementById("operation-id").value = item.id;
    document.getElementById("amount").value = item.amount;
    document.getElementById("date").value = item.date;
    document.getElementById("type").value = item.type;
    document.getElementById("categoryId").value = item.categoryId || "";
    document.getElementById("comment").value = item.comment || "";
}

function resetForm() {
    document.getElementById("form-title").textContent = "Новая операция";
    document.getElementById("operation-form").reset();
    document.getElementById("operation-id").value = "";
    document.getElementById("date").valueAsDate = new Date();
}

async function deleteOperation(id) {
    if (!confirm("Удалить операцию?")) {
        return;
    }
    await api("/api/operations/" + id, {method: "DELETE"});
    loadOperations();
}

document.getElementById("operation-form").addEventListener("submit", async function (event) {
    event.preventDefault();
    showError("error", "");
    const id = document.getElementById("operation-id").value;
    const categoryId = document.getElementById("categoryId").value;
    const body = {
        amount: document.getElementById("amount").value,
        date: document.getElementById("date").value,
        type: document.getElementById("type").value,
        comment: document.getElementById("comment").value,
        categoryId: categoryId ? Number(categoryId) : null
    };
    const response = await api(id ? "/api/operations/" + id : "/api/operations", {
        method: id ? "PUT" : "POST",
        body: JSON.stringify(body)
    });
    if (!response.ok) {
        const payload = await readJson(response);
        showError("error", payload && payload.error ? payload.error : "Не удалось сохранить");
        return;
    }
    resetForm();
    loadOperations();
});

document.getElementById("reset-button").addEventListener("click", resetForm);
document.getElementById("filter-button").addEventListener("click", loadOperations);

async function start() {
    const user = await requireAuth();
    if (!user) {
        return;
    }
    renderNav("operations.html");
    resetForm();
    await loadCategories();
    await loadOperations();
}

start();
