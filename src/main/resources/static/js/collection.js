// Koleksi disimpan di database (lewat /collections), bukan di localStorage,
// supaya koleksi tetap ada walau ganti browser dan hanya terlihat oleh pemiliknya.
document.addEventListener("DOMContentLoaded", () => {
  const grid = document.getElementById("collections-grid");
  const collectionsHeader = document.getElementById("collections-header");
  const modal = document.getElementById("collection-modal");
  const openButton = document.getElementById("create-collection-btn");
  const closeButton = document.getElementById("close-collection-modal");
  const cancelButton = document.getElementById("cancel-collection");
  const form = document.getElementById("collection-form");
  const nameInput = document.getElementById("collection-name");
  const error = document.getElementById("collection-error");
  const saveModal = document.getElementById("save-collection-modal");
  const options = document.getElementById("collection-options");
  const doneButton = document.getElementById("done-save-collection");
  const addButtons = document.querySelectorAll(".add-to-collection-btn");

  const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
  const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

  let selectedPicture;

  async function api(url, { method = "GET", body } = {}) {
    const headers = {};
    if (body !== undefined) headers["Content-Type"] = "application/json";
    if (method !== "GET" && csrfToken && csrfHeader) {
      headers[csrfHeader] = csrfToken;
    }

    const response = await fetch(url, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    });

    if (!response.ok) {
      let message = `Request failed (${response.status})`;
      try {
        const data = await response.json();
        if (data && data.error) message = data.error;
      } catch {
        // body bukan JSON, pakai pesan default
      }
      throw new Error(message);
    }

    if (response.status === 204 || response.status === 201) return null;

    const text = await response.text();
    return text ? JSON.parse(text) : null;
  }

  function createCoverPlaceholder() {
    const placeholder = document.createElement("div");
    placeholder.className = "collection-cover collection-placeholder";
    placeholder.setAttribute("aria-hidden", "true");

    const icon = document.createElement("span");
    icon.className = "material-symbols-outlined";
    icon.textContent = "folder";
    placeholder.appendChild(icon);

    return placeholder;
  }

  function createCollectionCover(name, coverUrl) {
    if (!coverUrl) return createCoverPlaceholder();

    const cover = document.createElement("img");
    cover.className = "collection-cover";
    cover.alt = name;
    cover.loading = "lazy";
    cover.addEventListener(
      "error",
      () => {
        cover.replaceWith(createCoverPlaceholder());
      },
      { once: true },
    );
    cover.src = coverUrl;
    return cover;
  }

  async function renderCollections() {
    if (!grid) return;

    collectionsHeader.hidden = false;
    grid.replaceChildren();

    let collections = [];
    try {
      collections = await api("/collections");
    } catch (err) {
      console.error("Could not load collections", err);
    }

    const createCard = document.createElement("button");
    createCard.type = "button";
    createCard.className = "collection-create-card";
    createCard.innerHTML = `
      <span class="material-symbols-outlined">add</span>
      <span>New collection</span>
    `;
    createCard.addEventListener("click", openModal);
    grid.appendChild(createCard);

    for (const collection of collections) {
      const card = document.createElement("button");
      card.type = "button";
      card.className = "collection-card";

      const info = document.createElement("div");
      info.className = "collection-info";

      const title = document.createElement("h3");
      title.textContent = collection.name;

      const count = document.createElement("p");
      count.textContent = `${collection.total ?? 0} photos`;

      info.append(title, count);
      card.append(
        createCollectionCover(collection.name, collection.cover),
        info,
      );
      card.addEventListener("click", () =>
        renderCollectionPictures(collection),
      );

      grid.appendChild(card);
    }
  }

  async function renderCollectionPictures(collection) {
    collectionsHeader.hidden = true;

    const header = document.createElement("div");
    header.className = "collection-detail-header";

    const back = document.createElement("button");
    back.type = "button";
    back.className = "btn-primary collection-back-btn";

    const backIcon = document.createElement("span");
    backIcon.className = "material-symbols-outlined";
    backIcon.setAttribute("aria-hidden", "true");
    backIcon.textContent = "arrow_back";
    back.append(backIcon, "Back to collections");
    back.addEventListener("click", renderCollections);

    const title = document.createElement("h3");
    title.textContent = collection.name;

    header.append(back, title);
    grid.replaceChildren(header);

    const photoGrid = document.createElement("div");
    photoGrid.className = "gallery-card-grid collection-detail-grid";
    grid.appendChild(photoGrid);

    let pictures = [];
    try {
      pictures = await api(`/collections/${encodeURIComponent(collection.id)}/pictures`);
    } catch (err) {
      console.error("Could not load collection pictures", err);
    }

    if (pictures.length === 0) {
      const empty = document.createElement("p");
      empty.textContent = "No saved photos in this collection yet.";
      empty.className = "gallery-empty";
      header.appendChild(empty);
      return;
    }

    for (const picture of pictures) {
      const item = document.createElement("article");
      item.className = "gallery-item";

      const image = createCollectionCover(picture.title, picture.image);

      const link = document.createElement("a");
      link.href = `/pictures/${encodeURIComponent(picture.id)}`;
      link.setAttribute("aria-label", picture.title);
      link.appendChild(image);

      const caption = document.createElement("div");
      caption.className = "gallery-caption";

      const pictureTitle = document.createElement("h3");
      pictureTitle.className = "gallery-title";
      pictureTitle.textContent = picture.title;

      caption.appendChild(pictureTitle);
      item.append(link, caption);
      photoGrid.appendChild(item);
    }
  }

  async function openSaveModal(picture) {
    selectedPicture = picture;
    options.replaceChildren();
    doneButton.disabled = true;
    saveModal.hidden = false;

    let collections = [];
    try {
      collections = await api("/collections");
    } catch (err) {
      options.textContent = "Could not load your collections.";
      console.error(err);
      return;
    }

    // satu foto hanya boleh ada di satu koleksi, jadi cek dulu
    try {
      const existing = await api(
        `/collections/of-picture/${encodeURIComponent(picture.id)}`,
      );
      if (existing && existing.name) {
        options.textContent = `This photo is already in ${existing.name}.`;
        return;
      }
    } catch (err) {
      console.error(err);
    }

    if (collections.length === 0) {
      options.textContent = "Create a collection in the Collections tab first.";
      return;
    }

    for (const collection of collections) {
      const label = document.createElement("label");
      label.className = "collection-option";

      const radio = document.createElement("input");
      radio.type = "radio";
      radio.name = "target-collection";
      radio.value = collection.id;
      radio.addEventListener("change", () => {
        doneButton.disabled = false;
      });

      label.append(radio, collection.name);
      options.appendChild(label);
    }
  }

  function closeSaveModal() {
    saveModal.hidden = true;
    selectedPicture = undefined;
  }

  async function addPictureToCollection() {
    if (!selectedPicture) return;

    const selected = options.querySelector(
      'input[name="target-collection"]:checked',
    );
    if (!selected) return;

    try {
      await api(
        `/collections/${encodeURIComponent(selected.value)}/pictures/${encodeURIComponent(selectedPicture.id)}`,
        { method: "POST" },
      );
      closeSaveModal();
    } catch (err) {
      options.textContent = err.message;
    }
  }

  function openModal() {
    modal.hidden = false;
    nameInput.value = "";
    error.textContent = "";
    nameInput.focus();
  }

  function closeModal() {
    modal.hidden = true;
  }

  for (const button of addButtons) {
    button.addEventListener("click", () => {
      const { id, title, image } = button.dataset;
      openSaveModal({ id, title, image });
    });
  }

  document.getElementById("close-save-collection")?.addEventListener("click", closeSaveModal);
  doneButton?.addEventListener("click", addPictureToCollection);
  saveModal?.addEventListener("click", (event) => {
    if (event.target === saveModal) closeSaveModal();
  });

  if (!grid || !collectionsHeader || !modal) return;

  openButton?.addEventListener("click", openModal);
  closeButton?.addEventListener("click", closeModal);
  cancelButton?.addEventListener("click", closeModal);

  modal.addEventListener("click", (event) => {
    if (event.target === modal) closeModal();
  });

  form.addEventListener("submit", async (event) => {
    event.preventDefault();

    const name = nameInput.value.trim();
    if (!name) return;

    try {
      await api("/collections", { method: "POST", body: { name } });
      closeModal();
      await renderCollections();
    } catch (err) {
      error.textContent = err.message;
    }
  });

  renderCollections();
});