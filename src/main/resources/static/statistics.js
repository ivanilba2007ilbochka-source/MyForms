const statisticsList = document.querySelector("#statistics-list");
const statisticsStatus = document.querySelector("#statistics-status");

function showStatisticsStatus(message, kind = "") {
    statisticsStatus.textContent = message;
    statisticsStatus.className = `status${kind ? ` is-${kind}` : ""}`;
}

function formatPercentage(value) {
    const percentage = Number(value);
    return Number.isFinite(percentage)
        ? `${new Intl.NumberFormat("uk-UA", { maximumFractionDigits: 1 }).format(percentage)}%`
        : "0%";
}

function createStatisticsCard(nomination) {
    const card = document.createElement("section");
    card.className = "nomination-card statistics-card";
    card.setAttribute("aria-labelledby", `statistics-title-${nomination.id}`);

    const heading = document.createElement("div");
    heading.className = "card-heading";

    const title = document.createElement("h2");
    title.className = "nomination-title";
    title.id = `statistics-title-${nomination.id}`;
    title.textContent = nomination.title;

    const total = document.createElement("p");
    total.className = "statistics-total";
    const voteCount = Number(nomination.allVotes);
    total.textContent = `${Number.isFinite(voteCount) ? voteCount : 0} голосів`;
    heading.append(title, total);

    if (nomination.description) {
        const description = document.createElement("p");
        description.className = "nomination-description statistics-description";
        description.textContent = nomination.description;
        heading.append(description);
    }

    const nominees = document.createElement("div");
    nominees.className = "statistics-nominees";

    for (const nominee of nomination.nomineeList ?? []) {
        const row = document.createElement("div");
        row.className = "statistics-nominee";

        const label = document.createElement("div");
        label.className = "statistics-nominee-label";

        const name = document.createElement("span");
        name.className = "statistics-nominee-name";
        name.textContent = nominee.name;

        const percentage = document.createElement("span");
        percentage.className = "statistics-percentage";
        percentage.textContent = formatPercentage(nominee.percentage);

        const track = document.createElement("div");
        track.className = "statistics-track";
        track.setAttribute("aria-hidden", "true");

        const bar = document.createElement("div");
        bar.className = "statistics-bar";
        const numericPercentage = Number(nominee.percentage);
        const width = Number.isFinite(numericPercentage)
            ? Math.min(100, Math.max(0, numericPercentage))
            : 0;
        bar.style.width = `${width}%`;

        label.append(name, percentage);
        track.append(bar);
        row.append(label, track);
        nominees.append(row);
    }

    card.append(heading, nominees);
    return card;
}

async function loadStatistics() {
    try {
        const response = await fetch("/api/statistics", {
            headers: { Accept: "application/json" },
            credentials: "same-origin"
        });
        if (!response.ok) {
            throw new Error(`Не вдалося завантажити статистику (HTTP ${response.status}).`);
        }

        const nominations = await response.json();
        if (!Array.isArray(nominations) || nominations.length === 0) {
            statisticsList.replaceChildren();
            showStatisticsStatus("Поки що немає номінацій для відображення.");
            return;
        }

        statisticsList.replaceChildren(...nominations.map(createStatisticsCard));
        showStatisticsStatus("");
    } catch (error) {
        showStatisticsStatus(error.message || "Не вдалося завантажити статистику.", "error");
    }
}

loadStatistics();
