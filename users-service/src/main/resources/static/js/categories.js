async function loadCategories() {
    const response = await api("/api/categories");
    const rows = response.ok ? await readJson(response) : [];
    const tbody = document.getElementById("categories-table");
    tbody.innerHTML = "";
    for (let i = 0; i < rows.length; i++) {
        const item = rows[i];
        const tr = document.createElement("tr");
        tr.innerHTML =
            "<td>" + item.name + "</td>" +
            '<td><button type="button" class="secondary edit-btn">Изменить</button> ' +
            '<button type="button" class="danger delete-btn">Удалить</button></td>';
        tr.querySelector(".edit-btn").addEventListener("click", function () {
            document.getElementById("category-id").value = item.id;
            document.getElementById("name").value = item.name;
        });
        tr.querySelector(".delete-btn").addEventListener("click", function () {
            deleteCategory(item.id);
        });
        tbody.appendChild(tr);
    }
}

function resetForm() {
    document.getElementById("category-form").reset();
    document.getElementById("category-id").value = "";
}

async function deleteCategory(id) {
    if (!confirm("Удалить категорию?")) {
        return;
    }
    const response = await api("/api/categories/" + id, {method: "DELETE"});
    if (!response.ok) {
        const payload = await readJson(response);
        showError("error", payload && payload.error ? payload.error : "Не удалось удалить");
        return;
    }
    showError("error", "");
    loadCategories();
}

document.getElementById("category-form").addEventListener("submit", async function (event) {
    event.preventDefault();
    showError("error", "");
    const id = document.getElementById("category-id").value;
    const body = JSON.stringify({name: document.getElementById("name").value});
    const response = await api(id ? "/api/categories/" + id : "/api/categories", {
        method: id ? "PUT" : "POST",
        body: body
    });
    if (!response.ok) {
        const payload = await readJson(response);
        showError("error", payload && payload.error ? payload.error : "Не удалось сохранить");
        return;
    }
    resetForm();
    loadCategories();
});

document.getElementById("reset-button").addEventListener("click", resetForm);

async function start() {
    const user = await requireAuth();
    if (!user) {
        return;
    }
    renderNav("categories.html");
    await loadCategories();
}

start();
