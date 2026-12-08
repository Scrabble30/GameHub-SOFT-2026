const message = document.querySelector("#page-message");
const cartContent = document.querySelector("#cart-content");
const checkoutContent = document.querySelector("#checkout-content");
const confirmation = document.querySelector("#confirmation");
const form = document.querySelector("#checkout-form");
let cart;
let offers = [];
let user;
let quotes = [];
let quoteVersion = 0;

function showStep(step) {
    cartContent.hidden = step !== "cart";
    checkoutContent.hidden = step !== "checkout";
    confirmation.hidden = step !== "confirmation";
    const steps = ["cart", "checkout", "confirmation"];
    const currentStep = steps.indexOf(step);
    steps.forEach((name, index) => {
        const element = document.querySelector("#step-" + name);
        element.classList.toggle("active", index === currentStep);
        element.classList.toggle("completed", index < currentStep);
        element.querySelector("b").textContent = index < currentStep ? "✓" : index + 1;
        if (index === currentStep) element.setAttribute("aria-current", "step");
        else element.removeAttribute("aria-current");
    });
    const headings = {
        cart: ["Your cart", "Tickets in your lineup.", "Review your match tickets and quantities before checkout."],
        checkout: ["Checkout", "Complete your order.", "Enter the ticket holder details below. All fields are required."],
        confirmation: ["Confirmation", "Demo purchase complete.", "No payment was made and no order was stored."]
    };
    [document.querySelector("#page-kicker").textContent, document.querySelector("#page-heading").textContent,
        document.querySelector("#page-intro").textContent] = headings[step];
}

function totalAmount(field) {
    return quotes.reduce((sum, quote) => sum + Math.round(Number(quote[field]) * 100), 0) / 100;
}

function formattedTotal() {
    const currency = quotes[0].currency;
    return formatCurrency(totalAmount("totalAmount"), currency) + (currency === "DKK" ? "" :
        " · " + formatCurrency(totalAmount("totalDkk"), "DKK") + " base price");
}

async function updateQuote() {
    const version = ++quoteVersion;
    document.querySelector("#checkout-button").disabled = true;
    document.querySelector("#complete").disabled = true;
    document.querySelector("#summary-total").textContent = "Loading…";
    try {
        let updated;
        try {
            updated = await Promise.all(cart.items.map(item => getCurrencyQuote(item.quantity)));
            if (version !== quoteVersion) return;
            clearRateWarning();
        } catch (error) {
            if (version !== quoteVersion) return;
            fallbackToDkk();
            updated = await Promise.all(cart.items.map(item => getCurrencyQuote(item.quantity)));
            if (version !== quoteVersion) return;
        }
        quotes = updated;
        renderCart();
        document.querySelector("#checkout-button").disabled = false;
        document.querySelector("#complete").disabled = false;
        return true;
    } catch (error) {
        if (version === quoteVersion) {
            quotes = [];
            message.textContent = "Could not load ticket prices. Please try again.";
        }
        return false;
    }
}

document.addEventListener("currencychange", () => {
    if (cart?.items.length && offers.length && confirmation.hidden) updateQuote();
});

function renderCart() {
    const list = document.querySelector("#cart-items");
    const summary = document.querySelector("#checkout-items");
    list.replaceChildren();
    summary.replaceChildren();
    cart.items.forEach((item, index) => {
        const offer = offers.find(match => match.matchId === item.matchId);
        const quote = quotes[index];
        const card = document.querySelector("#cart-item-template").content.firstElementChild.cloneNode(true);
        card.querySelector(".team-a").textContent = offer.teamA.slice(0, 2).toUpperCase();
        card.querySelector(".team-b").textContent = offer.teamB.slice(0, 2).toUpperCase();
        const title = offer.teamA + " vs " + offer.teamB;
        card.querySelector(".match-title").textContent = title;
        card.querySelector(".match-date").textContent = new Date(offer.startsAt).toLocaleString();
        card.querySelector(".match-venue").textContent = offer.venue;
        card.querySelector(".quantity").textContent = item.quantity;
        card.querySelector(".unit-price").textContent = "× " + formatCurrency(quote.unitAmount, quote.currency) +
            (quote.currency === "DKK" ? "" : " · " + formatCurrency(quote.unitDkk, "DKK") + " base price each");
        card.querySelector(".line-total").textContent = formatCurrency(quote.totalAmount, quote.currency);
        showRate(card.querySelector(".item-rate"), quote);
        const minus = card.querySelector(".minus");
        const plus = card.querySelector(".plus");
        minus.disabled = item.quantity <= 1;
        plus.disabled = item.quantity >= Math.min(offer.available, offer.limitPerUser);
        minus.addEventListener("click", () => changeQuantity(item, -1));
        plus.addEventListener("click", () => changeQuantity(item, 1));
        card.querySelector(".remove").addEventListener("click", () => removeItem(item));
        list.append(card);

        const row = document.createElement("div");
        const label = document.createElement("span");
        label.textContent = title + " · " + item.quantity + " ticket(s)";
        const amount = document.createElement("strong");
        amount.textContent = formatCurrency(quote.totalAmount, quote.currency);
        row.append(label, amount);
        summary.append(row);
    });
    document.querySelector("#summary-count").textContent = cart.items.reduce((sum, item) => sum + item.quantity, 0);
    document.querySelector("#summary-total").textContent = formattedTotal();
    document.querySelector("#checkout-grand-total").textContent = formattedTotal();
    showRate(document.querySelector("#checkout-rate"), quotes[0]);
}

function changeQuantity(item, change) {
    const offer = offers.find(match => match.matchId === item.matchId);
    const next = item.quantity + change;
    if (next < 1 || next > Math.min(offer.available, offer.limitPerUser)) return;
    item.quantity = next;
    saveCart(cart);
    updateQuote();
}

function removeItem(item) {
    cart.items = cart.items.filter(entry => entry.matchId !== item.matchId);
    if (!cart.items.length) {
        clearCart();
        cartContent.hidden = true;
        message.textContent = "Your cart is empty. Choose a match to get started.";
        return;
    }
    saveCart(cart);
    updateQuote();
}

function showReceipt(receipts) {
    if (!Array.isArray(receipts)) receipts = [receipts];
    showStep("confirmation");
    message.textContent = "";
    document.querySelector("#receipt-number").textContent = "Demo purchase complete. No payment was made.";
    const list = document.querySelector("#receipt-match");
    list.replaceChildren();
    receipts.forEach(receipt => {
        const row = document.createElement("span");
        const amount = receipt.quote ? formatCurrency(receipt.quote.totalAmount, receipt.quote.currency) :
            formatCurrency(receipt.totalDkk, "DKK");
        row.textContent = receipt.teamA + " vs " + receipt.teamB + " · " + receipt.quantity + " ticket(s) · " + amount;
        list.append(row);
    });
    const currency = receipts[0].quote?.currency || "DKK";
    const total = receipts.reduce((sum, receipt) => sum + Math.round(Number(
        receipt.quote?.totalAmount ?? receipt.totalDkk) * 100), 0) / 100;
    document.querySelector("#receipt-total").textContent = "Total: " + formatCurrency(total, currency);
    if (receipts[0].quote) showRate(document.querySelector("#receipt-rate"), receipts[0].quote);
    else document.querySelector("#receipt-rate").replaceChildren();
    const receipt = receipts[0];
    document.querySelector("#receipt-address").textContent = receipt.holderName + " · " + receipt.holderAddress + " · " + receipt.holderZip;
}

document.querySelector("#checkout-button").addEventListener("click", () => { message.textContent = ""; showStep("checkout"); });
document.querySelector("#back").addEventListener("click", () => { message.textContent = ""; showStep("cart"); });

form.addEventListener("submit", async event => {
    event.preventDefault();
    const button = document.querySelector("#complete");
    const name = document.querySelector("#holder-name").value.trim();
    const address = document.querySelector("#holder-address").value.trim();
    const zip = document.querySelector("#holder-zip").value.trim();
    if (!name || !address || !/^[0-9]{4}$/.test(zip)) {
        message.textContent = "Enter your name, address and a four-digit Danish ZIP code.";
        return;
    }
    if (quotes.length !== cart.items.length) return;
    if (!cart.pending) {
        cart.pending = { holderName: name, holderAddress: address, holderZip: zip,
            items: cart.items.map(item => ({ matchId: item.matchId, quantity: item.quantity, requestId: crypto.randomUUID() })) };
        cart.items.forEach(item => { item.offer = offers.find(offer => offer.matchId === item.matchId); });
    }
    cart.pending.currency = quotes[0].currency;
    cart.pending.items.forEach((item, index) => {
        item.reviewedRate = quotes[index].rate;
        item.reviewedDate = quotes[index].rateDate;
        item.reviewedUnitDkk = quotes[index].unitDkk;
    });
    saveCart(cart);
    button.disabled = true;
    document.querySelectorAll("[data-currency-picker] select").forEach(select => { select.disabled = true; });
    message.textContent = "Completing purchase…";
    try {
        const csrfResponse = await fetch("/api/auth/csrf");
        if (!csrfResponse.ok) throw new Error("Could not verify session. Please retry.");
        const csrf = await csrfResponse.json();
        const response = await fetch("/api/mysql/tickets/checkout", {
            method: "POST",
            headers: { "Content-Type": "application/json", [csrf.headerName]: csrf.token },
            body: JSON.stringify(cart.pending)
        });
        if (!response.ok) {
            if (response.status === 401 || response.status === 403) throw new Error("Please sign in again and retry.");
            const problem = await response.json().catch(() => ({}));
            if (response.status === 400 || response.status === 404 || response.status === 409) {
                delete cart.pending;
                saveCart(cart);
                setPending(false);
            }
            if (response.status === 409 && problem.quote) {
                await updateQuote();
                throw new Error("The exchange rate changed. Please review the new total and confirm again.");
            }
            throw new Error(problem.detail || "Purchase failed. Please retry.");
        }
        const receipts = await response.json();
        sessionStorage.setItem(RECEIPT_KEY, JSON.stringify({ owner: user.email, receipt: receipts }));
        clearCart();
        showReceipt(receipts);
    } catch (error) {
        message.textContent = error.message || "Connection failed. Please retry.";
        setPending(Boolean(cart.pending));
    } finally {
        button.disabled = quotes.length !== cart.items.length;
        document.querySelectorAll("[data-currency-picker] select").forEach(select => { select.disabled = false; });
    }
});

function setPending(pending) {
    for (const input of form.querySelectorAll("input")) input.readOnly = pending;
    document.querySelector("#back").disabled = pending;
    document.querySelector("#complete").textContent = pending ? "Retry purchase" : "Complete purchase";
}

async function start() {
    const userResponse = await fetch("/api/auth/me");
    if (!userResponse.ok) {
        message.textContent = "Please sign in to view your cart.";
        return;
    }
    user = await userResponse.json();
    const receipt = sessionStorage.getItem(RECEIPT_KEY);
    if (receipt) {
        sessionStorage.removeItem(RECEIPT_KEY);
        const saved = JSON.parse(receipt);
        if (saved.owner === user.email) {
            showReceipt(saved.receipt);
            return;
        }
    }
    cart = readCart();
    if (!cart || cart.owner !== user.email || !cart.items?.length) {
        message.textContent = "Your cart is empty. Choose a match to get started.";
        return;
    }
    if (cart.pending) {
        offers = cart.items.map(item => item.offer);
        document.querySelector("#holder-name").value = cart.pending.holderName;
        document.querySelector("#holder-address").value = cart.pending.holderAddress;
        document.querySelector("#holder-zip").value = cart.pending.holderZip;
    } else {
        const response = await fetch("/api/mysql/tickets/offers");
        if (!response.ok) throw new Error("Could not load match availability.");
        offers = await response.json();
    }
    if (cart.items.some(item => !offers.find(offer => offer && offer.matchId === item.matchId && offer.available >= item.quantity))) {
        message.textContent = "A match is no longer available in the requested quantity. Choose another match.";
        return;
    }
    if (!await updateQuote()) return;
    if (cart.pending) {
        setPending(true);
        showStep("checkout");
        message.textContent = "Your previous purchase needs confirmation. Retry to see the result.";
    } else {
        showStep("cart");
        message.textContent = "";
    }
}
start().catch(error => { message.textContent = error.message; });
