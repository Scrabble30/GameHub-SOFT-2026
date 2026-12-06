const allowedCurrencies = ["DKK", "EUR", "USD", "GBP", "SEK", "NOK"];
let selectedCurrency = localStorage.getItem("gamehub-currency") || "DKK";
if (!allowedCurrencies.includes(selectedCurrency)) selectedCurrency = "DKK";

function currencyControls() {
    document.querySelectorAll("[data-currency-picker]").forEach(container => {
        container.innerHTML = '<label>Display currency <select aria-label="Display currency"></select></label>';
        const select = container.querySelector("select");
        for (const code of allowedCurrencies) select.add(new Option(code, code));
        select.value = selectedCurrency;
        select.addEventListener("change", () => {
            selectedCurrency = select.value;
            localStorage.setItem("gamehub-currency", selectedCurrency);
            document.querySelectorAll("[data-currency-picker] select").forEach(other => { other.value = selectedCurrency; });
            document.dispatchEvent(new Event("currencychange"));
        });
    });
}

async function getCurrencyQuote(quantity) {
    const response = await fetch("/api/mysql/currency/quote?currency=" + encodeURIComponent(selectedCurrency) +
        "&quantity=" + encodeURIComponent(quantity));
    if (!response.ok) throw new Error("Exchange rates are unavailable. Prices are shown in DKK.");
    return response.json();
}

function formatCurrency(amount, currency) {
    return new Intl.NumberFormat(undefined, { style: "currency", currency }).format(amount);
}

function rateText(quote) {
    if (quote.currency === "DKK") return "";
    return (quote.cached ? "Cached rate" : "Rate") + ": 1 DKK = " + quote.rate + " " + quote.currency +
        " (rate date: " + quote.rateDate + ") · Exchange rates: Frankfurter (frankfurter.dev)";
}

function showRate(element, quote) {
    element.replaceChildren();
    const description = rateText(quote);
    if (!description) return;

    const details = document.createElement("details");
    const summary = document.createElement("summary");
    summary.textContent = (quote.cached ? "Cached rate from " : "Rate from ") + quote.rateDate;
    const information = document.createElement("span");
    information.textContent = description;
    details.append(summary, information);
    element.append(details);
}

function fallbackToDkk() {
    selectedCurrency = "DKK";
    localStorage.setItem("gamehub-currency", selectedCurrency);
    document.querySelectorAll("[data-currency-picker] select").forEach(select => { select.value = "DKK"; });
    document.querySelectorAll("[data-currency-picker] select option").forEach(option => {
        option.disabled = option.value !== "DKK";
    });
    document.querySelectorAll("[data-rate-warning]").forEach(item => {
        item.textContent = "Exchange rates are unavailable. Prices are shown in DKK. ";
        const retry = document.createElement("button");
        retry.type = "button";
        retry.className = "text-link";
        retry.textContent = "Retry";
        retry.addEventListener("click", retryRates);
        item.append(retry);
        item.hidden = false;
    });
}

async function retryRates() {
    try {
        const response = await fetch("/api/mysql/currency/quote?currency=EUR&quantity=1");
        if (!response.ok) return;
        document.querySelectorAll("[data-currency-picker] select option").forEach(option => { option.disabled = false; });
        clearRateWarning();
    } catch {
        // Keep DKK available until the API responds.
    }
}

function clearRateWarning() {
    document.querySelectorAll("[data-rate-warning]").forEach(item => { item.hidden = true; });
}

currencyControls();
