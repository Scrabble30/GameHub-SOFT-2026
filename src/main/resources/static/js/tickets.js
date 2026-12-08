const matches = document.querySelector("#matches");
const feedback = document.querySelector("#feedback");
const dialog = document.querySelector("#ticket-dialog");
let user;
let selectedOffer;
let quantity = 1;
let dialogVersion = 0;
let listVersion = 0;
let offers = [];

async function showPrices() {
    const version = ++listVersion;
    try {
        const quote = await getCurrencyQuote(1);
        if (version !== listVersion) return;
        clearRateWarning();
        for (const price of matches.querySelectorAll(".price")) {
            price.querySelector("strong").textContent = formatCurrency(quote.unitAmount, quote.currency);
            price.querySelector("small").textContent = quote.currency === "DKK" ? "per ticket" : formatCurrency(quote.unitDkk, "DKK") + " base price";
        }
        document.querySelectorAll(".match-rate").forEach(note => { showRate(note, quote); });
    } catch (error) {
        if (version !== listVersion) return;
        fallbackToDkk();
        await showPricesInDkk();
    }
}

async function showPricesInDkk() {
    const quote = await getCurrencyQuote(1);
    matches.querySelectorAll(".price").forEach(price => { price.querySelector("strong").textContent = formatCurrency(quote.unitDkk, "DKK"); price.querySelector("small").textContent = "per ticket"; });
    document.querySelectorAll(".match-rate").forEach(note => { note.textContent = ""; });
}

function quantityInCart() {
    const cart = readCart();
    return cart?.owner === user.email ? cart.items.find(item => item.matchId === selectedOffer.matchId)?.quantity || 0 : 0;
}

async function updateDialog() {
    const version = ++dialogVersion;
    const max = Math.max(0, Math.min(selectedOffer.available, selectedOffer.limitPerUser) - quantityInCart());
    document.querySelector("#add-cart").disabled = max === 0;
    if (max === 0) {
        document.querySelector("#dialog-error").textContent = "You already have the maximum number of tickets for this match in your cart.";
    }
    document.querySelector("#dialog-quantity").textContent = quantity;
    document.querySelector("#dialog-availability").textContent = selectedOffer.available + " seats available";
    document.querySelector("#dialog-total").textContent = "Loading…";
    try {
        const quote = await getCurrencyQuote(quantity);
        if (version !== dialogVersion) return;
        document.querySelector("#dialog-total").textContent = formatCurrency(quote.totalAmount, quote.currency);
        document.querySelector("#dialog-base").textContent = quote.currency === "DKK" ? "" : formatCurrency(quote.totalDkk, "DKK") + " base price";
        showRate(document.querySelector("#dialog-rate"), quote);
    } catch (error) {
        if (version !== dialogVersion) return;
        fallbackToDkk();
        const quote = await getCurrencyQuote(quantity);
        if (version !== dialogVersion) return;
        document.querySelector("#dialog-total").textContent = formatCurrency(quote.totalDkk, "DKK");
        document.querySelector("#dialog-base").textContent = "";
        document.querySelector("#dialog-rate").textContent = error.message;
        showPricesInDkk();
    }
    document.querySelector("#decrease").disabled = quantity <= 1;
    document.querySelector("#increase").disabled = quantity >= max;
}

document.querySelector("#decrease").addEventListener("click", () => { quantity--; updateDialog(); });
document.querySelector("#increase").addEventListener("click", () => { quantity++; updateDialog(); });
document.querySelector("#cancel").addEventListener("click", () => dialog.close());
document.querySelector("#add-cart").addEventListener("click", () => {
    const existing = readCart();
    if (existing?.owner === user.email && existing.pending) {
        document.querySelector("#dialog-error").textContent = "Finish or retry your pending purchase before changing the cart.";
        return;
    }
    const total = quantityInCart() + quantity;
    if (total > Math.min(selectedOffer.available, selectedOffer.limitPerUser)) {
        document.querySelector("#dialog-error").textContent = "You cannot add more tickets for this match.";
        return;
    }
    const cart = existing?.owner === user.email ? existing : { owner: user.email, items: [] };
    const item = cart.items.find(item => item.matchId === selectedOffer.matchId);
    if (item) item.quantity = total;
    else cart.items.push({ matchId: selectedOffer.matchId, quantity: total });
    saveCart(cart);
    dialog.close();
    window.location.href = "/cart.html";
});

function renderOffer(offer) {
    const card = document.createElement("article");
    card.className = "match-card panel";
    card.innerHTML = `<div class="match-teams"><small>Upcoming match</small><div class="teams"><span class="team-avatar"></span><div><strong class="team-a"></strong><span class="versus">VS</span><strong class="team-b"></strong></div><span class="team-avatar team-avatar-b"></span></div></div><div class="match-details"><div><svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="3" y="5" width="18" height="16" rx="2"/><path d="M7 3v4m10-4v4M3 10h18"/></svg><span><small>Date</small><strong class="date"></strong></span></div><div><svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg><span><small>Start time</small><strong class="time"></strong></span></div><div><svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M20 10c0 5-8 11-8 11S4 15 4 10a8 8 0 1 1 16 0Z"/><circle cx="12" cy="10" r="2.5"/></svg><span><small>Venue</small><strong class="venue"></strong></span></div></div><div class="purchase"><small>Availability</small><strong class="availability accent"></strong><div class="price"><strong></strong><small></small></div><small class="match-rate rate-note"></small><button type="button"></button></div>`;
    const start = new Date(offer.startsAt);
    card.querySelector(".team-a").textContent = offer.teamA;
    card.querySelector(".team-b").textContent = offer.teamB;
    card.querySelector(".team-avatar").textContent = offer.teamA.slice(0, 2).toUpperCase();
    card.querySelector(".team-avatar-b").textContent = offer.teamB.slice(0, 2).toUpperCase();
    card.querySelector(".date").textContent = start.toLocaleDateString(undefined, { year: "numeric", month: "short", day: "numeric" });
    card.querySelector(".time").textContent = start.toLocaleTimeString(undefined, { hour: "2-digit", minute: "2-digit" });
    card.querySelector(".venue").textContent = offer.venue;
    card.querySelector(".availability").textContent = offer.available ? offer.available + " seats left" : "Sold out";
    card.querySelector(".price strong").textContent = offer.unitPriceDkk + " DKK";
    card.querySelector(".price small").textContent = "per ticket";
    if (offer.available > 0 && offer.available <= 10) card.querySelector(".availability").classList.add("low-availability");
    const button = card.querySelector("button");
    button.disabled = offer.available === 0;
    button.textContent = offer.available === 0 ? "Sold out" : user ? "Buy →" : "Sign in to buy";
    button.addEventListener("click", () => {
        if (!user) { window.location.href = "/login.html"; return; }
        selectedOffer = offer;
        quantity = 1;
        document.querySelector("#dialog-match").textContent = offer.teamA + " vs " + offer.teamB;
        document.querySelector("#dialog-date").textContent = start.toLocaleString();
        document.querySelector("#dialog-venue").textContent = offer.venue;
        document.querySelector("#dialog-error").textContent = "";
        updateDialog();
        dialog.showModal();
    });
    matches.append(card);
}

async function start() {
    const response = await fetch("/api/auth/me");
    user = response.ok ? await response.json() : null;
    if (user) document.querySelector("#account-status").textContent = "Signed in as " + user.email;
    const offersResponse = await fetch("/api/mysql/tickets/offers");
    if (!offersResponse.ok) throw new Error("Could not load upcoming matches.");
    const offers = await offersResponse.json();
    feedback.textContent = offers.length ? "" : "No upcoming matches with tickets.";
    offers.forEach(renderOffer);
    await showPrices();
}
start().catch(error => { feedback.textContent = error.message; });

document.addEventListener("currencychange", () => {
    showPrices();
    if (dialog.open && selectedOffer) updateDialog();
});
