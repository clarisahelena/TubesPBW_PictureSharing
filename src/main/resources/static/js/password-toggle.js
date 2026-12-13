document.querySelectorAll(".password-toggle").forEach((button) => {
    const input = button.parentElement.querySelector("input");
    const icon = button.querySelector(".icons");

    button.addEventListener("click", () => {
        const show = input.type === "password";
        input.type = show ? "text" : "password";
        icon.classList.toggle("icon-visibility", !show);
        icon.classList.toggle("icon-visibility-off", show);
        button.setAttribute("aria-label", show ? "Hide password" : "Show password");
        button.setAttribute("aria-pressed", String(show));
    });
});
