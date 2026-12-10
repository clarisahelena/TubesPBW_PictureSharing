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
        problem = "File harus berupa gambar JPG, PNG, atau GIF.";
      } else if (file.size > MAX_SIZE) {
        problem = "Ukuran file maksimal 5 MB.";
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
        problem = "Semua kolom password wajib diisi.";
      } else if (next.length < 8 || next.length > 20) {
        problem = "Password baru harus 8 sampai 20 karakter.";
      } else if (next !== confirm) {
        problem = "Konfirmasi password tidak sama.";
      } else if (next === current) {
        problem = "Password baru harus berbeda dari password saat ini.";
      }

      if (problem) {
        event.preventDefault();
        pwError.textContent = problem;
        pwError.hidden = false;
      }
    });
  }
})();
