// Input tag bebas: pengguna mengetik tag sendiri, tiap tag jadi chip + hidden input "tagNames".
(function () {
  const MAX_TAGS = 10;

  const tagInput = document.getElementById("photo-tag");
  const addButton = document.getElementById("photo-tag-add");
  const tagList = document.getElementById("photo-tags");
  const statusBox = document.getElementById("photo-tag-status");
  const form = document.getElementById("picture-form");

  if (!tagInput || !addButton || !tagList) {
    return;
  }

  const tags = new Set(); // nama tag huruf kecil, untuk cek duplikat

  function normalize(raw) {
    return raw.trim().replace(/^#+/, "").trim().toLowerCase();
  }

  // Tag yang sudah dirender server (mode edit / form dikembalikan karena error).
  tagList.querySelectorAll("li").forEach((item) => {
    const hidden = item.querySelector('input[name="tagNames"]');
    if (hidden) {
      tags.add(normalize(hidden.value));
    }
  });

  function addTag() {
    const name = normalize(tagInput.value);
    tagInput.focus();

    if (!name) {
      statusBox.textContent = "Enter a tag name.";
      return false;
    }
    if (tags.has(name)) {
      statusBox.textContent = "This tag has already been added.";
      return false;
    }
    if (tags.size >= MAX_TAGS) {
      statusBox.textContent = "You can add up to " + MAX_TAGS + " tags.";
      return false;
    }

    const item = document.createElement("li");

    const label = document.createElement("span");
    label.textContent = "#" + name;

    const hidden = document.createElement("input");
    hidden.type = "hidden";
    hidden.name = "tagNames";
    hidden.value = name;

    const remove = document.createElement("button");
    remove.type = "button";
    remove.textContent = "x";
    remove.setAttribute("aria-label", "Remove tag " + name);

    item.append(label, hidden, remove);
    tagList.append(item);
    tags.add(name);
    tagInput.value = "";
    statusBox.textContent = "";
    return true;
  }

  // Remove tag (event delegation supaya tag dari server juga bisa dihapus).
  tagList.addEventListener("click", (event) => {
    const button = event.target.closest("button");
    if (!button) {
      return;
    }
    const item = button.closest("li");
    const hidden = item.querySelector('input[name="tagNames"]');
    if (hidden) {
      tags.delete(normalize(hidden.value));
    }
    item.remove();
    tagInput.focus();
    statusBox.textContent = "";
  });

  addButton.addEventListener("click", addTag);
  tagInput.addEventListener("keydown", (event) => {
    if (event.key === "Enter" && !event.isComposing) {
      event.preventDefault(); // jangan submit form, cukup tambah tag
      addTag();
    }
  });

  // Kalau pengguna sudah mengetik tag tapi lupa klik "Tambah tag", tambahkan saat submit.
  if (form) {
    form.addEventListener("submit", () => {
      if (tagInput.value.trim() !== "") {
        addTag();
      }
    });
  }
})();
