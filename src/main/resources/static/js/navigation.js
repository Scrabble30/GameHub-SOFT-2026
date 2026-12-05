fetch("/api/auth/me").then(response => response.ok ? response.json() : null).then(user => {
    document.querySelectorAll("[data-user]").forEach(element => { element.textContent = user ? "◉  " + user.email : "◉  Guest"; });
}).catch(() => {});
