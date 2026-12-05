const matches = document.querySelector("#matches");
const feedback = document.querySelector("#feedback");
let signedIn = false;

function renderOffer(offer) {
    const card = document.createElement("article");
    card.className = "match-card panel";
    const start = new Date(offer.startsAt);
    card.innerHTML = `<div class="match-teams"><small>Upcoming match</small><div class="teams"><span class="team-avatar"></span><div><strong class="team-a"></strong><span class="versus">VS</span><strong class="team-b"></strong></div><span class="team-avatar team-avatar-b"></span></div></div><div class="match-details"><div><small>Date</small><strong class="date"></strong></div><div><small>Start time</small><strong class="time"></strong></div><div><small>Venue</small><strong class="venue"></strong></div></div><div class="purchase"><small>Availability</small><strong class="availability accent"></strong><div class="price"></div><form><label class="visually-hidden">Number of tickets</label><select aria-label="Number of tickets"></select><button type="submit"></button></form></div><div class="order-message" role="status" hidden></div>`;
    card.querySelector(".team-a").textContent = offer.teamA;
    card.querySelector(".team-b").textContent = offer.teamB;
    card.querySelector(".team-avatar").textContent = offer.teamA.slice(0, 2).toUpperCase();
    card.querySelector(".team-avatar-b").textContent = offer.teamB.slice(0, 2).toUpperCase();
    card.querySelector(".date").textContent = start.toLocaleDateString(undefined, { year: "numeric", month: "short", day: "numeric" });
    card.querySelector(".time").textContent = start.toLocaleTimeString(undefined, { hour: "2-digit", minute: "2-digit" });
    card.querySelector(".venue").textContent = offer.venue;
    card.querySelector(".price").textContent = offer.unitPriceDkk + " DKK per ticket";
    const select = card.querySelector("select");
    const button = card.querySelector("button");
    const message = card.querySelector(".order-message");
    let requestId;
    function update() {
        card.querySelector(".availability").textContent = offer.available ? offer.available + " seats left" : "Sold out";
        select.replaceChildren();
        for (let n = 1; n <= Math.min(offer.available, offer.limitPerUser); n++) select.add(new Option(n, n));
        button.disabled = !signedIn || offer.available === 0;
        button.textContent = !signedIn ? "Sign in to buy" : offer.available ? "Buy tickets" : "Sold out";
    }
    select.addEventListener("change", () => { requestId = undefined; });
    card.querySelector("form").addEventListener("submit", async event => {
        event.preventDefault();
        const quantity = Number(select.value);
        button.disabled = select.disabled = true;
        message.hidden = false;
        message.textContent = "Submitting purchase…";
        try {
            requestId ??= crypto.randomUUID();
            const token = await fetch("/api/auth/csrf");
            if (!token.ok) throw new Error("Could not verify session.");
            const csrf = await token.json();
            const response = await fetch("/api/mysql/tickets/" + offer.matchId, { method: "POST", headers: { "Content-Type": "application/json", [csrf.headerName]: csrf.token }, body: JSON.stringify({ quantity, requestId }) });
            if (!response.ok) {
                if ([401, 403].includes(response.status)) throw new Error("Please sign in again.");
                const problem = await response.json();
                throw new Error(problem.detail || "Purchase failed.");
            }
            const order = await response.json();
            message.textContent = `✓  Order confirmed · ${order.quantity} ticket(s) · Order #${order.orderId} · ${order.totalDkk} DKK`;
            offer.available -= order.quantity;
            requestId = undefined;
        } catch (error) { message.textContent = error.message; }
        finally { select.disabled = false; update(); }
    });
    update();
    matches.append(card);
}

async function start() {
    const user = await fetch("/api/auth/me");
    signedIn = user.ok;
    if (signedIn) document.querySelector("#account-status").textContent = "Signed in as " + (await user.json()).email;
    const response = await fetch("/api/mysql/tickets");
    if (!response.ok) throw new Error("Could not load upcoming matches.");
    const offers = await response.json();
    feedback.textContent = offers.length ? "" : "No upcoming matches with tickets.";
    offers.forEach(renderOffer);
}
start().catch(error => { feedback.textContent = error.message; });
