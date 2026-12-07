const CART_KEY = "gamehub-ticket-cart";
const RECEIPT_KEY = "gamehub-ticket-receipt";

function readCart() {
    try {
        const cart = JSON.parse(localStorage.getItem(CART_KEY));
        if (!cart) return null;
        // Keep carts created before support for multiple matches.
        if (!cart.items && cart.matchId) {
            cart.items = [{ matchId: cart.matchId, quantity: cart.quantity, offer: cart.offer }];
            if (cart.pending) {
                const pending = cart.pending;
                cart.pending = { holderName: pending.holderName, holderAddress: pending.holderAddress,
                    holderZip: pending.holderZip,
                    items: [{ matchId: cart.matchId, quantity: pending.quantity, requestId: pending.requestId }] };
            }
        }
        return cart;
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
    const cart = readCart();
    if (badge) badge.textContent = cart?.items?.reduce((sum, item) => sum + item.quantity, 0) || 0;
}

updateCartCount();
