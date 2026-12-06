const tagInput = document.getElementById("photo-tag");
const addButton = document.getElementById("photo-tag-add");
const tagList = document.getElementById("photo-tags");
const status = document.getElementById("photo-tag-status");
const tags = new Set();

function addTag() {
  const name = tagInput.value.trim().replace(/^#+/, "").trim();
  const key = name.toLowerCase();
  tagInput.focus();

  if (!name) {
    status.textContent = "Masukkan nama tag.";
    return;
  }
  if (tags.has(key)) {
    status.textContent = "Tag ini sudah ditambahkan.";
    return;
  }

  const item = document.createElement("li");
  const label = document.createElement("span");
  label.textContent = "#" + name;

  const remove = document.createElement("button");
  remove.type = "button";
  remove.textContent = "×";
  remove.setAttribute("aria-label", "Hapus tag " + name);
  remove.addEventListener("click", () => {
    tags.delete(key);
    tagInput.focus();
    item.remove();
    status.textContent = "";
  });

  tags.add(key);
  item.append(label, remove);
  tagList.append(item);
  tagInput.value = "";
  status.textContent = "";
}

addButton.addEventListener("click", addTag);
tagInput.addEventListener("keydown", (event) => {
  if (event.key === "Enter" && !event.isComposing) {
    event.preventDefault();
    addTag();
  }
});
