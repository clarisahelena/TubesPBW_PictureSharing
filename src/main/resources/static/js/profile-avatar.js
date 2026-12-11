// Foto profil + validasi password di sisi klien (validasi server tetap berjalan).
(function () {
  const MAX_SIZE = 5 * 1024 * 1024; // 5 MB, sama dengan batas di FileStorageService
  const ALLOWED_TYPES = ["image/jpeg", "image/png", "image/gif"];

  //ganti foto profil
  const avatarForm = document.getElementById("avatar-form");
  const avatarFile = document.getElementById("avatar-file");
  const avatarError = document.getElementById("avatar-error");

  if (avatarForm && avatarFile) {
    avatarFile.addEventListener("change", function () {
      avatarError.hidden = true;
      const file = avatarFile.files[0];
      if (!file) {
        return;
      }

      let problem = "";
      if (!ALLOWED_TYPES.includes(file.type)) {
        problem = "Choose a JPG, PNG, or GIF image.";
      } else if (file.size > MAX_SIZE) {
        problem = "The file must be 5 MB or smaller.";
      }

      if (problem) {
        avatarError.textContent = problem;
        avatarError.hidden = false;
        avatarFile.value = ""; // kosongkan supaya file yang salah tidak terkirim
        return;
      }

      avatarForm.submit(); // file valid maka bisa langsung diunggah
    });
  }

  //ganti password
  const pwForm = document.getElementById("password-form");
  const pwError = document.getElementById("password-client-error");

  if (pwForm) {
    pwForm.addEventListener("submit", function (event) {
      pwError.hidden = true;
      const current = document.getElementById("currentPassword").value;
      const next = document.getElementById("newPassword").value;
      const confirm = document.getElementById("confirmPassword").value;

      let problem = "";
      if (current === "" || next === "" || confirm === "") {
        problem = "All password fields are required.";
      } else if (next.length < 8 || next.length > 20) {
        problem = "The new password must be 8 to 20 characters long.";
      } else if (next !== confirm) {
        problem = "The passwords do not match.";
      } else if (next === current) {
        problem = "The new password must differ from your current password.";
      }

      if (problem) {
        event.preventDefault();
        pwError.textContent = problem;
        pwError.hidden = false;
      }
    });
  }
})();
