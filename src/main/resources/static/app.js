const ballot = document.querySelector("#ballot");
const nominationList = document.querySelector("#nomination-list");
const statusMessage = document.querySelector("#status");
const progressLabel = document.querySelector("#progress-label");
const progressCount = document.querySelector("#progress-count");
const progressBar = document.querySelector("#progress-bar");
const submitButton = document.querySelector("#submit-button");
const createPanel = document.querySelector("#create-panel");
const createForm = document.querySelector("#create-form");
const openCreateForm = document.querySelector("#open-create-form");
const closeCreateForm = document.querySelector("#close-create-form");
const addNomineeButton = document.querySelector("#add-nominee");
const nomineeFields = document.querySelector("#nominee-fields");
const saveNominationButton = document.querySelector("#save-nomination");

let nominations = [];

function showStatus(message, kind = "") {
    statusMessage.textContent = message;
    statusMessage.className = `status${kind ? ` is-${kind}` : ""}`;
}

function updateProgress() {
    const selectedCount = nominations.filter((nomination) =>
        ballot.querySelector(`input[name="nomination-${nomination.id}"]:checked`)
    ).length;

    progressLabel.textContent = "Ваш прогрес";
    progressCount.textContent = `${selectedCount} з ${nominations.length}`;
    progressBar.style.width = `${nominations.length ? (selectedCount / nominations.length) * 100 : 0}%`;
}

function createNominationCard(nomination, index) {
    const card = document.createElement("section");
    card.className = "nomination-card";
    card.setAttribute("aria-labelledby", `nomination-title-${nomination.id}`);

    const heading = document.createElement("div");
    heading.className = "card-heading";

    const number = document.createElement("span");
    number.className = "card-number";
    number.textContent = String(index + 1).padStart(2, "0");

    const headingText = document.createElement("div");
    const title = document.createElement("h2");
    title.className = "nomination-title";
    title.id = `nomination-title-${nomination.id}`;
    title.textContent = nomination.title;

    headingText.append(title);
    if (nomination.description) {
        const description = document.createElement("p");
        description.className = "nomination-description";
        description.textContent = nomination.description;
        headingText.append(description);
    }
    heading.append(number, headingText);

    const deleteButton = document.createElement("button");
    deleteButton.className = "delete-button";
    deleteButton.type = "button";
    deleteButton.textContent = "Видалити";
    deleteButton.setAttribute("aria-label", `Видалити номінацію ${nomination.title}`);
    deleteButton.addEventListener("click", () => deleteNomination(nomination));
    heading.append(deleteButton);

    const options = document.createElement("div");
    options.className = "options";
    options.setAttribute("role", "radiogroup");
    options.setAttribute("aria-labelledby", title.id);

    for (const nominee of nomination.nomineeList ?? []) {
        const label = document.createElement("label");
        label.className = "option";

        const input = document.createElement("input");
        input.type = "radio";
        input.name = `nomination-${nomination.id}`;
        input.value = nominee.id;
        input.required = true;
        input.addEventListener("change", updateProgress);

        const name = document.createElement("span");
        name.textContent = nominee.name;

        label.append(input, name);
        options.append(label);
    }

    card.append(heading, options);
    return card;
}

async function deleteNomination(nomination) {
    if (!window.confirm(`Видалити номінацію "${nomination.title}" разом із номінантами?`)) {
        return;
    }

    try {
        const response = await fetch(`/api/nominations/${nomination.id}`, {
            method: "DELETE"
        });
        if (!response.ok) {
            throw new Error(`Не вдалося видалити номінацію (HTTP ${response.status}).`);
        }
        showStatus(`Номінацію "${nomination.title}" видалено.`, "success");
        await loadNominations();
    } catch (error) {
        showStatus(error.message, "error");
    }
}

async function loadNominations() {
    try {
        const response = await fetch("/api/nominations", {
            headers: { Accept: "application/json" }
        });
        if (!response.ok) {
            throw new Error(`Не вдалося завантажити номінації (HTTP ${response.status}).`);
        }

        nominations = await response.json();
        if (!Array.isArray(nominations) || nominations.length === 0) {
            throw new Error("Поки що немає доступних номінацій.");
        }

        nominationList.replaceChildren(
            ...nominations.map(createNominationCard)
        );
        ballot.hidden = false;
        updateProgress();
        showStatus("");
    } catch (error) {
        showStatus(`${error.message} Перевірте, що сервер запущений і в базі є номінації.`, "error");
        progressLabel.textContent = "Номінації недоступні";
    }
}

ballot.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (!ballot.reportValidity()) {
        return;
    }

    const votes = nominations.map((nomination) => ({
        nominationId: nomination.id,
        nomineeId: Number(ballot.querySelector(`input[name="nomination-${nomination.id}"]:checked`).value)
    }));

    submitButton.disabled = true;
    submitButton.querySelector("span").textContent = "Надсилаємо…";
    showStatus("");

    try {
        const response = await fetch("/api/votes", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                Accept: "application/json"
            },
            body: JSON.stringify({ votes })
        });

        if (!response.ok) {
            let detail = "";
            try {
                const body = await response.json();
                detail = body.detail || body.message || "";
            } catch {
                detail = "";
            }
            throw new Error(detail || `Сервер відхилив голоси (HTTP ${response.status}).`);
        }

        showStatus("Дякуємо! Ваші голоси прийнято.", "success");
        ballot.querySelectorAll("input").forEach((input) => {
            input.disabled = true;
        });
        submitButton.querySelector("span").textContent = "Голоси надіслано";
    } catch (error) {
        showStatus(`${error.message} Оновіть сторінку та спробуйте ще раз.`, "error");
        submitButton.disabled = false;
        submitButton.querySelector("span").textContent = "Надіслати голоси";
    }
});

function addNomineeField(value = "") {
    const row = document.createElement("div");
    row.className = "nominee-row";

    const input = document.createElement("input");
    input.className = "nominee-name";
    input.type = "text";
    input.placeholder = "Ім’я номінанта";
    input.maxLength = 120;
    input.required = true;
    input.value = value;

    const removeButton = document.createElement("button");
    removeButton.className = "remove-nominee";
    removeButton.type = "button";
    removeButton.textContent = "×";
    removeButton.setAttribute("aria-label", "Прибрати номінанта");
    removeButton.addEventListener("click", () => {
        row.remove();
        if (nomineeFields.children.length === 0) {
            addNomineeField();
        }
    });

    row.append(input, removeButton);
    nomineeFields.append(row);
    input.focus();
}

function openCreatePanel() {
    createPanel.hidden = false;
    createPanel.scrollIntoView({ behavior: "smooth", block: "start" });
    document.querySelector("#nomination-title").focus();
}

function closeCreatePanel() {
    createPanel.hidden = true;
    openCreateForm.focus();
}

openCreateForm.addEventListener("click", openCreatePanel);
closeCreateForm.addEventListener("click", closeCreatePanel);
addNomineeButton.addEventListener("click", () => addNomineeField());

createForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    if (!createForm.reportValidity()) {
        return;
    }

    const title = document.querySelector("#nomination-title").value.trim();
    const description = document.querySelector("#nomination-description").value.trim();
    const nomineeNames = [...nomineeFields.querySelectorAll(".nominee-name")]
        .map((input) => input.value.trim())
        .filter(Boolean);

    if (!title || nomineeNames.length === 0) {
        showStatus("Вкажіть назву номінації та хоча б одного номінанта.", "error");
        return;
    }

    saveNominationButton.disabled = true;
    saveNominationButton.querySelector("span").textContent = "Створюємо…";

    try {
        const response = await fetch("/api/create", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                Accept: "application/json"
            },
            body: JSON.stringify({
                title,
                description,
                nomineeRecordList: nomineeNames.map((name) => ({ id: null, name }))
            })
        });

        if (!response.ok) {
            let detail = "";
            try {
                const body = await response.json();
                detail = body.detail || body.message || "";
            } catch {
                detail = "";
            }
            throw new Error(detail || `Не вдалося створити номінацію (HTTP ${response.status}).`);
        }

        createForm.reset();
        nomineeFields.replaceChildren();
        addNomineeField();
        closeCreatePanel();
        showStatus(`Номінацію "${title}" створено.`, "success");
        await loadNominations();
    } catch (error) {
        showStatus(error.message, "error");
    } finally {
        saveNominationButton.disabled = false;
        saveNominationButton.querySelector("span").textContent = "Створити номінацію";
    }
});

addNomineeField();
loadNominations();
