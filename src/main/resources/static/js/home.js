// Homepage banner slideshow (Ejan).
// Each <img class="banner-slide"> carries its own data-category and data-tags;
// the [Category] word and the 3 tag pills are swapped to match the current slide.
document.addEventListener("DOMContentLoaded", () => {
    const banner = document.querySelector(".home-banner");
    if (!banner) return;

    const slides = banner.querySelectorAll(".banner-slide");
    const categoryWord = banner.querySelector(".banner-category");
    const tagLinks = banner.querySelectorAll(".home-tags .tags");
    const tagIds = window.TAG_IDS || {};

    let current = 0;
    let timer = null;

    function show(index) {
        current = (index + slides.length) % slides.length;
        const slide = slides[current];

        slides.forEach((s, i) => s.classList.toggle("is-active", i === current));

        categoryWord.textContent = slide.dataset.category;

        const tags = slide.dataset.tags.split(",");
        tagLinks.forEach((link, i) => {
            link.textContent = "#" + (tags[i] || "");
            link.hidden = !tags[i];

            const id = tagIds[tags[i]];
            link.href = id ? "/gallery?tags=" + id : "/gallery";
        });
    }

    function restartTimer() {
        if (slides.length < 2) return;
        clearInterval(timer);
        timer = setInterval(() => show(current + 1), 6000);
    }

    banner.querySelector(".banner-prev").addEventListener("click", () => {
        show(current - 1);
        restartTimer();
    });
    banner.querySelector(".banner-next").addEventListener("click", () => {
        show(current + 1);
        restartTimer();
    });

    // pause while the user is hovering or typing in the search box
    banner.addEventListener("mouseenter", () => clearInterval(timer));
    banner.addEventListener("mouseleave", restartTimer);
    banner.addEventListener("focusin", () => clearInterval(timer));
    banner.addEventListener("focusout", restartTimer);

    show(0);
    restartTimer();
});
