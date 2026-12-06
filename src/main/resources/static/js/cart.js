const CART_KEY = "gamehub-ticket-cart";
const RECEIPT_KEY = "gamehub-ticket-receipt";

function readCart() {
    try {
        return JSON.parse(localStorage.getItem(CART_KEY));
    } catch {
        return null;
    }
}

function saveCart(cart) {
    localStorage.setItem(CART_KEY, JSON.stringify(cart));
    updateCartCount();
}

function clearCart() {
    localStorage.removeItem(CART_KEY);
    updateCartCount();
}

function updateCartCount() {
    const badge = document.querySelector("[data-cart-count]");
    if (badge) badge.textContent = readCart()?.quantity || 0;
}

updateCartCount();
