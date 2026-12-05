const form = document.querySelector("#ticket-form");
const match = document.querySelector("#match");
const quantity = document.querySelector("#quantity");
const buy = document.querySelector("#buy");
const feedback = document.querySelector("#feedback");
let offers = [];
let signedIn = false;
let sending = false;
let requestId;

function showOffer() {
    const offer = offers[match.selectedIndex];
    if (!offer) return;
    quantity.max = Math.min(offer.available, offer.limitPerUser);
    document.querySelector("#offer").textContent =
        offer.venue + " · " + offer.unitPriceDkk + " DKK per ticket · " + offer.available + " seats left";
    buy.disabled = sending || !signedIn || offer.available === 0;
    buy.textContent = !signedIn ? "Sign in to buy" : offer.available === 0 ? "Sold out" : "Buy tickets";
}

async function start() {
    const user = await fetch("/api/auth/me");
    signedIn = user.ok;
    if (signedIn) {
        const account = await user.json();
        document.querySelector("#account-status").textContent = "Signed in as " + account.email;
    }
    const response = await fetch("/api/mysql/tickets");
    if (!response.ok) throw new Error("Could not load matches. Check that the database and application are running.");
    offers = await response.json();
    for (const offer of offers) {
        match.add(new Option(offer.teamA + " vs " + offer.teamB + " · " + offer.startsAt.replace("T", " "), offer.matchId));
    }
    form.hidden = offers.length === 0;
    feedback.textContent = offers.length ? "" : "No upcoming matches with tickets.";
    showOffer();
}

form.addEventListener("input", () => { requestId = undefined; showOffer(); });
form.addEventListener("submit", async event => {
    event.preventDefault();
    if (sending) return;
    const offer = offers[match.selectedIndex];
    const count = quantity.valueAsNumber;
    sending = true;
    match.disabled = quantity.disabled = buy.disabled = true;
    feedback.textContent = "Submitting purchase…";
    try {
        requestId ??= crypto.randomUUID();
        const token = await fetch("/api/auth/csrf");
        if (!token.ok) throw new Error("Could not verify session.");
        const csrf = await token.json();
        const response = await fetch("/api/mysql/tickets/" + offer.matchId, {
            method: "POST",
            headers: { "Content-Type": "application/json", [csrf.headerName]: csrf.token },
            body: JSON.stringify({ quantity: count, requestId })
        });
        if (!response.ok) {
            if ([401, 403].includes(response.status)) throw new Error("Please sign in again.");
            const problem = await response.json();
            throw new Error(problem.detail || "Purchase failed.");
        }
        const order = await response.json();
        feedback.textContent = "Order #" + order.orderId + ": " + order.quantity + " ticket(s), " + order.totalDkk + " DKK.";
        offer.available -= order.quantity;
        requestId = undefined;
    } catch (error) {
        feedback.textContent = error.message;
    } finally {
        sending = false;
        match.disabled = quantity.disabled = false;
        showOffer();
    }
});
start().catch(error => { feedback.textContent = error.message; });
