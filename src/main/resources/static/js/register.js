// ngecek username ke server pas user lagi ngetik
const usernameInput = document.getElementById('username');
const usernameStatus = document.getElementById('usernameStatus');

// ngecek aturan password pas user lagi ngetik
const passwordInput = document.getElementById('password');
const passwordRuleItems = document.querySelectorAll('#passwordRules li');

// ngecek konfirmasi password
const confirmInput = document.getElementById('confirmPassword');
const confirmStatus = document.getElementById('confirmStatus');

// aturan password. kalau mau nambah aturan, tambah di sini dan di <li> register.html
const passwordChecks = {
    length: (value) => value.length >= 8 && value.length <= 20
};

// username
let usernameTimer = null;

if (usernameInput) {
    usernameInput.addEventListener('input', () => {
        // tunggu 400 ms setelah user berhenti ngetik, biar ga kirim request tiap huruf
        clearTimeout(usernameTimer);
        const value = usernameInput.value.trim();

        if (value.length < 3) {
            setStatus(usernameStatus, '', '');
            return;
        }
        if (value.length > 50) {
            setStatus(usernameStatus, 'Username must be at most 50 characters.', 'error');
            return;
        }

        setStatus(usernameStatus, 'Checking...', '');
        usernameTimer = setTimeout(() => checkUsername(value), 400);
    });
}

async function checkUsername(value) {
    try {
        const response = await fetch('/register/check-username?username=' + encodeURIComponent(value));
        const data = await response.json();

        // kalau user udah ngetik lagi, hasil yang lama dibuang aja
        if (usernameInput.value.trim() !== value) return;

        if (data.available) {
            setStatus(usernameStatus, 'Username is available.', 'success');
        } else {
            setStatus(usernameStatus, 'Username is already taken.', 'error');
        }
    } catch (error) {
        setStatus(usernameStatus, 'Could not check username. Try again.', 'error');
    }
}

// password
function updatePasswordRules() {
    if (!passwordInput) return;
    const value = passwordInput.value;

    passwordRuleItems.forEach((item) => {
        const passed = passwordChecks[item.dataset.rule](value);
        item.classList.toggle('valid', passed);
        // merah cuma muncul setelah user mulai ngetik, biar kolom kosong ga langsung merah
        item.classList.toggle('invalid', value.length > 0 && !passed);
    });
}

// konfirmasi password
function updateConfirmStatus() {
    if (!confirmInput) return;
    const confirmValue = confirmInput.value;

    if (confirmValue.length === 0) {
        setStatus(confirmStatus, '', '');
    } else if (confirmValue === passwordInput.value) {
        setStatus(confirmStatus, 'Passwords match.', 'success');
    } else {
        setStatus(confirmStatus, 'Passwords do not match.', 'error');
    }
}

if (passwordInput) {
    passwordInput.addEventListener('input', () => {
        updatePasswordRules();
        updateConfirmStatus();
    });
}

if (confirmInput) {
    confirmInput.addEventListener('input', updateConfirmStatus);
}

// helper buat nulis pesan dan warnanya
function setStatus(element, text, type) {
    if (!element) return;
    element.textContent = text;
    element.className = type ? 'auth-hint ' + type : 'auth-hint';
}

// pas halaman dibuka lagi setelah error dari server, status langsung dihitung ulang
updatePasswordRules();
updateConfirmStatus();