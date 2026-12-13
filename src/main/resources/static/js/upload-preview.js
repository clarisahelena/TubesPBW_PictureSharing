// Pratinjau foto + validasi di sisi klien (validasi server tetap berjalan).
const MAX_SIZE = 5 * 1024 * 1024;
const ALLOWED_TYPES = ["image/jpeg", "image/png", "image/gif"];
const MAX_DESCRIPTION = 120;
const MAX_TITLE = 100;

const form = document.getElementById("picture-form");
const fileInput = document.getElementById("photo-file");
const preview = document.getElementById("photo-preview");
const title = document.getElementById("photo-title");
const description = document.getElementById("photo-description");
const counter = document.getElementById("description-count");
const errorBox = document.getElementById("client-error");

function showError(message) {
  errorBox.textContent = message;
  errorBox.hidden = false;
}

function clearError() {
  errorBox.textContent = "";
  errorBox.hidden = true;
}

// Mengembalikan pesan error untuk file, atau "" kalau file boleh dipakai.
function checkFile(file) {
  if (!ALLOWED_TYPES.includes(file.type)) {
    return "Choose a JPG, PNG, or GIF image.";
  }
  if (file.size > MAX_SIZE) {
    return "The file must be 5 MB or smaller.";
  }
  return "";
}

function updateCounter() {
  counter.textContent = description.value.length + "/" + MAX_DESCRIPTION;
}

if (form) {
  updateCounter();
  description.addEventListener("input", updateCounter);

  fileInput.addEventListener("change", () => {
    clearError();
    const file = fileInput.files[0];
    if (!file) {
      return;
    }

    const problem = checkFile(file);
    if (problem) {
      showError(problem);
      fileInput.value = ""; // kosongkan supaya file yang salah tidak terkirim
      return;
    }

    preview.src = URL.createObjectURL(file);
    preview.hidden = false;
  });

  form.addEventListener("submit", (event) => {
    clearError();

    const file = fileInput.files[0];
    if (file) {
      const problem = checkFile(file);
      if (problem) {
        event.preventDefault();
        showError(problem);
        return;
      }
    }

    if (title.value.trim() === "") {
      event.preventDefault();
      showError("Title is required.");
      title.focus();
      return;
    }
    if (title.value.length > MAX_TITLE) {
      event.preventDefault();
      showError("Title must be at most 100 characters.");
      return;
    }
    if (description.value.trim() === "") {
      event.preventDefault();
      showError("Description is required.");
      description.focus();
      return;
    }
    if (description.value.length > MAX_DESCRIPTION) {
      event.preventDefault();
      showError("Description must be at most 120 characters.");
      return;
    }

    if (!form.querySelector('input[name="tagNames"]')) {
      event.preventDefault();
      showError("Add at least one tag.");
    }
  });
}