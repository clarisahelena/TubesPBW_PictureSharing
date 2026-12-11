document.addEventListener("DOMContentLoaded", () => {
  const favoriteButtons = document.querySelectorAll(".fav-btn");

  const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;

  const csrfHeader = document.querySelector(
    'meta[name="_csrf_header"]',
  )?.content;

  favoriteButtons.forEach((button) => {
    button.addEventListener("click", async () => {
      const pictureId = button.dataset.id;

      if (!pictureId || button.disabled) return;

      // Simpan status sebelumnya untuk antisipasi request gagal
      const previousState = button.classList.contains("active");

      button.disabled = true;

      try {
        const response = await fetch(
          `/pictures/${encodeURIComponent(pictureId)}/favorite`,
          {
            method: "POST",
            headers: {
              [csrfHeader]: csrfToken,
            },
          },
        );

        if (!response.ok) {
          throw new Error(`HTTP error: ${response.status}`);
        }

        const data = await response.json();

        button.classList.toggle("active", data.favorited);

        button.setAttribute("aria-pressed", String(data.favorited));
      } catch (error) {
        console.error("Gagal menyimpan favorite:", error);

        // Kembalikan status sebelumnya jika gagal
        button.classList.toggle("active", previousState);

        alert("Gagal menyimpan foto. Silakan coba lagi.");
      } finally {
        button.disabled = false;
      }
    });
  });
});
