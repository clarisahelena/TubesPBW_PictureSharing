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
  let selectedPicture;

  const STORAGE_KEY = "picture-sharing-collections";

  const demoCollections = [
    {
      id: "demo-1",
      name: "Architecture",
      cover: "/uploads/sample4.png",
    },
    {
      id: "demo-2",
      name: "Golden Hour",
      cover: "/uploads/sample1.png",
    },
    {
      id: "demo-3",
      name: "Nature",
      cover: "/uploads/sample3.png",
    },
  ];

  function getCollections() {
    const stored = localStorage.getItem(STORAGE_KEY);

    if (stored !== null) {
      const collections = JSON.parse(stored);
      let updated = false;

      demoCollections.forEach((demo, index) => {
        const oldCover = `/images/demo/photo-0${index + 1}.jpg`;
        const collection = collections.find(({ id, cover }) =>
          id === demo.id && cover === oldCover,
        );
        if (!collection) return;

        collection.cover = demo.cover;
        updated = true;
      });

      if (updated) saveCollections(collections);
      return collections;
    }

    localStorage.setItem(STORAGE_KEY, JSON.stringify(demoCollections));
    return demoCollections;
  }

  function saveCollections(collections) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(collections));
  }

  function findPictureCollection(collections, pictureId) {
    return collections.find(({ pictures }) => pictures?.some(({ id }) => id === pictureId));
  }

  function openSaveModal(picture) {
    selectedPicture = picture;
    options.replaceChildren();
    doneButton.disabled = true;

    const collections = getCollections();
    const existingCollection = findPictureCollection(collections, picture.id);
    saveModal.hidden = false;
    if (existingCollection) {
      options.textContent = `This photo is already in ${existingCollection.name}.`;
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

    if (collections.length === 0) {
      options.textContent = "Create a collection in the Collections tab first.";
    }
  }

  function closeSaveModal() {
    saveModal.hidden = true;
    selectedPicture = undefined;
  }

  function addPictureToCollection() {
    if (!selectedPicture) return;

    const selected = options.querySelector('input[name="target-collection"]:checked');
    if (!selected) return;

    const collections = getCollections();
    const collection = collections.find(({ id }) => id === selected.value);
    if (!collection || findPictureCollection(collections, selectedPicture.id)) {
      openSaveModal(selectedPicture);
      return;
    }

    const pictures = collection.pictures ??= [];
    pictures.push(selectedPicture);

    saveCollections(collections);
    closeSaveModal();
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

  function createCollectionCover(collection) {
    if (!collection.cover) return createCoverPlaceholder();

    const cover = document.createElement("img");
    cover.className = "collection-cover";
    cover.alt = collection.name;
    cover.loading = "lazy";
    cover.addEventListener("error", () => {
      cover.replaceWith(createCoverPlaceholder());
    }, { once: true });
    cover.src = collection.cover;
    return cover;
  }

  function renderCollections() {
    const collections = getCollections();

    collectionsHeader.hidden = false;
    grid.innerHTML = "";

    const createCard = document.createElement("button");
    createCard.type = "button";
    createCard.className = "collection-create-card";
    createCard.innerHTML = `
      <span class="material-symbols-outlined">add</span>
      <span>New collection</span>
    `;

    createCard.addEventListener("click", openModal);
    grid.appendChild(createCard);

    collections.forEach((collection) => {
      const card = document.createElement("button");
      card.type = "button";
      card.className = "collection-card";

      const info = document.createElement("div");
      info.className = "collection-info";

      const title = document.createElement("h3");
      title.textContent = collection.name;

      const count = document.createElement("p");
      count.textContent = `${collection.pictures?.length ?? 0} photos`;

      info.append(title, count);
      const latestPicture = collection.pictures?.at(-1);
      const cover = latestPicture ? latestPicture.image : collection.cover;
      card.append(createCollectionCover({ name: collection.name, cover }), info);
      card.addEventListener("click", () => renderCollectionPictures(collection));

      grid.appendChild(card);
    });
  }

  function renderCollectionPictures(collection) {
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

    const pictures = collection.pictures ?? [];
    if (pictures.length === 0) {
      const empty = document.createElement("p");
      empty.textContent = "No saved photos in this collection yet.";
      empty.className = "gallery-empty";
      header.appendChild(empty);
    }

    for (const picture of pictures) {
      const item = document.createElement("article");
      item.className = "gallery-item";
      const image = createCollectionCover({ name: picture.title, cover: picture.image });
      const link = document.createElement("a");
      link.href = `pictures/${encodeURIComponent(picture.id)}`;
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
      renderPictureMetadata(`${link.href}/metadata`, caption);
    }
  }

  async function renderPictureMetadata(url, caption) {
    try {
      const response = await fetch(url, { headers: { Accept: "application/json" } });
      if (!response.ok) return;

      const { description, tags } = await response.json();
      if (description) {
        const text = document.createElement("p");
        text.textContent = description;
        caption.appendChild(text);
      }

      if (tags.length > 0) {
        const list = document.createElement("ul");
        list.className = "gallery-tags";
        for (const tag of tags) {
          const item = document.createElement("li");
          item.textContent = `#${tag}`;
          list.appendChild(item);
        }
        caption.appendChild(list);
      }
    } catch (error) {
      console.error("Could not load collection photo metadata", error);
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
  closeButton.addEventListener("click", closeModal);
  cancelButton.addEventListener("click", closeModal);

  modal.addEventListener("click", (event) => {
    if (event.target === modal) closeModal();
  });

  form.addEventListener("submit", (event) => {
    event.preventDefault();

    const name = nameInput.value.trim();

    if (!name) return;

    const collections = getCollections();

    const duplicate = collections.some(
      (collection) => collection.name.toLowerCase() === name.toLowerCase(),
    );

    if (duplicate) {
      error.textContent = "Collection already exists.";
      return;
    }

    collections.push({
      id: crypto.randomUUID(),
      name,
    });

    saveCollections(collections);
    renderCollections();
    closeModal();
  });

  renderCollections();
});
