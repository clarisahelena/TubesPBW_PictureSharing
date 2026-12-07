// Pratinjau foto + validasi di sisi klien (validasi server tetap berjalan).
const MAX_SIZE = 5 * 1024 * 1024; // 5 MB, sama dengan batas di server
const ALLOWED_TYPES = ["image/jpeg", "image/png", "image/gif"];
const MAX_DESCRIPTION = 120;

const form = document.getElementById("picture-form");
const fileInput = document.getElementById("photo-file");
const preview = document.getElementById("photo-preview");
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
    return "File harus berupa gambar JPG, PNG, atau GIF.";
  }
  if (file.size > MAX_SIZE) {
    return "Ukuran file maksimal 5 MB.";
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

    if (description.value.trim() === "") {
      event.preventDefault();
      showError("Deskripsi wajib diisi.");
      description.focus();
      return;
    }
    if (description.value.length > MAX_DESCRIPTION) {
      event.preventDefault();
      showError("Deskripsi maksimal 120 karakter.");
      return;
    }

    if (!form.querySelector('input[name="tagIds"]:checked')) {
      event.preventDefault();
      showError("Pilih minimal satu tag.");
    }
  });
}