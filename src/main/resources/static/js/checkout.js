const message = document.querySelector("#page-message");
const cartContent = document.querySelector("#cart-content");
const checkoutContent = document.querySelector("#checkout-content");
const confirmation = document.querySelector("#confirmation");
const form = document.querySelector("#checkout-form");
let cart;
let offer;
let user;
let currentQuote;
let quoteVersion = 0;

async function updateQuote() {
    const version = ++quoteVersion;
    document.querySelector("#checkout-button").disabled = true;
    document.querySelector("#complete").disabled = true;
    document.querySelector("#summary-total").textContent = "Loading…";
    try {
        const quote = await getCurrencyQuote(cart.quantity);
        if (version !== quoteVersion) return;
        currentQuote = quote;
        clearRateWarning();
    } catch (error) {
        if (version !== quoteVersion) return;
        fallbackToDkk();
        currentQuote = await getCurrencyQuote(cart.quantity);
        if (version !== quoteVersion) return;
    }
    renderCart();
    document.querySelector("#checkout-button").disabled = false;
    document.querySelector("#complete").disabled = false;
}
document.addEventListener("currencychange", () => { if (cart && offer && confirmation.hidden) updateQuote(); });


function showStep(step) {
    cartContent.hidden = step !== "cart";
    checkoutContent.hidden = step !== "checkout";
    confirmation.hidden = step !== "confirmation";
    for (const name of ["cart", "checkout", "confirmation"]) {
        document.querySelector("#step-" + name).classList.toggle("active", name === step);
    }
    const headings = {
        cart: ["Your cart", "Tickets in your lineup.", "Review your match tickets and quantity before checkout."],
        checkout: ["Checkout", "Complete your order.", "Enter the ticket holder details below. All fields are required."],
        confirmation: ["Confirmation", "Demo purchase complete.", "No payment was made and no order was stored."]
    };
    [document.querySelector("#page-kicker").textContent, document.querySelector("#page-heading").textContent,
        document.querySelector("#page-intro").textContent] = headings[step];
}

function renderCart() {
    if (!currentQuote) return;
    const total = formatCurrency(currentQuote.totalAmount, currentQuote.currency);
    const base = currentQuote.currency === "DKK" ? "" : " · " + formatCurrency(currentQuote.totalDkk, "DKK") + " base price";
    document.querySelector("#match-title").textContent = offer.teamA + " vs " + offer.teamB;
    document.querySelector("#cart-team-a").textContent = offer.teamA.slice(0, 2).toUpperCase();
    document.querySelector("#cart-team-b").textContent = offer.teamB.slice(0, 2).toUpperCase();
    document.querySelector("#match-date").textContent = new Date(offer.startsAt).toLocaleString();
    document.querySelector("#match-venue").textContent = offer.venue;
    document.querySelector("#quantity").textContent = cart.quantity;
    document.querySelector("#unit-price").textContent = "× " + formatCurrency(currentQuote.unitAmount, currentQuote.currency) +
        (currentQuote.currency === "DKK" ? "" : " · " + formatCurrency(currentQuote.unitDkk, "DKK") + " base price each");
    document.querySelector("#line-total").textContent = total + base;
    showRate(document.querySelector("#cart-rate"), currentQuote);
    document.querySelector("#summary-count").textContent = cart.quantity;
    document.querySelector("#summary-total").textContent = total + base;
    document.querySelector("#checkout-match").textContent = offer.teamA + " vs " + offer.teamB;
    document.querySelector("#checkout-total").textContent = total;
    document.querySelector("#checkout-grand-total").textContent = total + base;
    showRate(document.querySelector("#checkout-rate"), currentQuote);
    document.querySelector("#checkout-quantity").textContent = cart.quantity + " ticket(s)";
    document.querySelector("#minus").disabled = cart.quantity <= 1;
    document.querySelector("#plus").disabled = cart.quantity >= Math.min(offer.available, offer.limitPerUser);
}

function showReceipt(receipt) {
    showStep("confirmation");
    message.textContent = "";
    document.querySelector("#receipt-number").textContent = receipt.demo ? "Demo purchase complete. No payment was made." : "Order #" + receipt.orderId;
    const quote = receipt.quote;
    const amount = quote ? formatCurrency(quote.totalAmount, quote.currency) +
        (quote.currency === "DKK" ? "" : " · " + formatCurrency(quote.totalDkk, "DKK") + " base price")
        : formatCurrency(receipt.totalDkk, "DKK");
    document.querySelector("#receipt-match").textContent = receipt.teamA + " vs " + receipt.teamB + " · " +
        receipt.quantity + " ticket(s) · " + amount;
    if (quote) showRate(document.querySelector("#receipt-rate"), quote);
    else document.querySelector("#receipt-rate").replaceChildren();
    document.querySelector("#receipt-address").textContent = receipt.holderName + " · " +
        receipt.holderAddress + " · " + receipt.holderZip;
}

document.querySelector("#minus").addEventListener("click", () => { cart.quantity--; saveCart(cart); updateQuote(); });
document.querySelector("#plus").addEventListener("click", () => { cart.quantity++; saveCart(cart); updateQuote(); });
document.querySelector("#remove").addEventListener("click", () => {
    clearCart();
    cartContent.hidden = true;
    message.textContent = "Your cart is empty. Choose a match to get started.";
});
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
    if (!currentQuote) return;
    if (!cart.pending) {
        cart.pending = { quantity: cart.quantity, requestId: crypto.randomUUID(),
            holderName: name, holderAddress: address, holderZip: zip };
        cart.offer = offer;
    }
    cart.pending.currency = currentQuote.currency;
    cart.pending.reviewedRate = currentQuote.rate;
    cart.pending.reviewedDate = currentQuote.rateDate;
    cart.pending.reviewedUnitDkk = currentQuote.unitDkk;
    saveCart(cart);
    button.disabled = true;
    document.querySelectorAll("[data-currency-picker] select").forEach(select => { select.disabled = true; });
    message.textContent = "Completing purchase…";
    try {
        const csrfResponse = await fetch("/api/auth/csrf");
        if (!csrfResponse.ok) throw new Error("Could not verify session. Please retry.");
        const csrf = await csrfResponse.json();
        const response = await fetch("/api/mysql/tickets/" + cart.matchId, {
            method: "POST",
            headers: { "Content-Type": "application/json", [csrf.headerName]: csrf.token },
            body: JSON.stringify(cart.pending)
        });
        if (!response.ok) {
            if (response.status === 401 || response.status === 403) throw new Error("Please sign in again and retry.");
            const problem = await response.json().catch(() => ({}));
            if (response.status === 409 && problem.quote) {
                currentQuote = problem.quote;
                renderCart();
                delete cart.pending;
                delete cart.offer;
                saveCart(cart);
                setPending(false);
                throw new Error("The exchange rate changed. Please review the new total and confirm again.");
            }
            if (response.status === 400 || response.status === 404 || response.status === 409) {
                delete cart.pending;
                delete cart.offer;
                saveCart(cart);
                setPending(false);
            }
            throw new Error(problem.detail || "Purchase failed. Please retry.");
        }
        const receipt = await response.json();
        sessionStorage.setItem(RECEIPT_KEY, JSON.stringify({ owner: user.email, receipt }));
        clearCart();
        showReceipt(receipt);
    } catch (error) {
        message.textContent = error.message || "Connection failed. Please retry.";
        setPending(Boolean(cart.pending));
    } finally {
        button.disabled = false;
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
    if (!cart || cart.owner !== user.email) {
        message.textContent = "Your cart is empty. Choose a match to get started.";
        return;
    }
    if (cart.pending) {
        offer = cart.offer;
        document.querySelector("#holder-name").value = cart.pending.holderName;
        document.querySelector("#holder-address").value = cart.pending.holderAddress;
        document.querySelector("#holder-zip").value = cart.pending.holderZip;
        await updateQuote();
        setPending(true);
        showStep("checkout");
        message.textContent = "Your previous purchase needs confirmation. Retry to see the result.";
        return;
    }
    const offersResponse = await fetch("/api/mysql/tickets");
    if (!offersResponse.ok) throw new Error("Could not load match availability.");
    offer = (await offersResponse.json()).find(item => item.matchId === cart.matchId);
    if (!offer || offer.available < cart.quantity) {
        message.textContent = "This match is no longer available in the requested quantity. Choose another match.";
        return;
    }
    await updateQuote();
    showStep("cart");
    message.textContent = "";
}
start().catch(error => { message.textContent = error.message; });
