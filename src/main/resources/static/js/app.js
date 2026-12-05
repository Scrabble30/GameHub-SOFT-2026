const form = document.querySelector("#player-form");
const playerNameInput = document.querySelector("#player-name");
const statusMessage = document.querySelector("#status");
const result = document.querySelector("#result");
const submitButton = form.querySelector("button");
const example = document.querySelector("#example");

example.addEventListener("click", () => {
    playerNameInput.value = "Frost";
    form.requestSubmit();
});

async function getJson(url) {
    const response = await fetch(url);
    if (!response.ok) {
        if (response.status === 404) return null;
        throw new Error(`Request failed (${response.status}).`);
    }
    return response.json();
}

form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const nickname = playerNameInput.value.trim();
    if (!nickname) return;

    form.closest("main").classList.add("lookup-active");
    setLoading(true);
    try {
        const player = await getJson(`/api/mysql/players/lookup?nickname=${encodeURIComponent(nickname)}`);
        if (!player) throw new Error("Player not found in the GameHub database.");
        const stats = await getJson(`/api/mysql/players/${encodeURIComponent(player.id)}/statistics`);
        if (!stats) throw new Error(`No statistics are available for ${player.nickname} yet.`);
        renderPlayer(player.nickname, stats);
        result.hidden = false;
        statusMessage.textContent = `Stats loaded for ${player.nickname}.`;
    } catch (error) {
        statusMessage.textContent = `Could not load player stats: ${error.message}`;
        statusMessage.classList.add("error");
    } finally {
        setLoading(false);
    }
});

function renderPlayer(name, stats) {
    const number = value => Number.isFinite(value) ? value.toLocaleString("en-US") : "—";
    const show = (id, value) => document.getElementById(id).textContent = value;
    show("handle", name);
    show("games", number(stats.gamesPlayed));
    show("rate", Number.isFinite(stats.winRate) ? number(stats.winRate) + "%" : "—");
    show("wins", number(stats.wins));
    show("losses", number(stats.losses));
    show("initial", name.charAt(0).toUpperCase());
    show("kills", number(stats.kills));
    show("deaths", number(stats.deaths));
    show("assists", number(stats.assists));
    const updated = stats.updatedAt ? new Date(stats.updatedAt) : null;
    show("stats-updated", updated && !Number.isNaN(updated.getTime()) ? updated.toLocaleString() : "—");
    document.querySelector("#circle").style.setProperty("--rate", Math.min(100, Math.max(0, stats.winRate ?? 0)) + "%");
}

function setLoading(isLoading) {
    submitButton.disabled = isLoading;
    example.disabled = isLoading;
    submitButton.textContent = isLoading ? "Loading…" : "Search player →";
    if (isLoading) {
        result.hidden = true;
        statusMessage.textContent = "Loading player statistics…";
        statusMessage.classList.remove("error");
    }
}
