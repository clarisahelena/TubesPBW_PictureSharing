// notif "undo" buat semua form yang punya data-confirm.
// klik hapus -> notif muncul, ada tombol Undo selama 5 detik.
// kalau ga di-undo, baru form-nya benar-benar dikirim ke server.
(function () {
    // durasi undo dalam milidetik. harus sama dengan durasi animasi di admin-actions.css
    const UNDO_MS = 5000;

    // form yang lagi nunggu (cuma satu yang boleh nunggu dalam satu waktu)
    let pending = null;

    // bikin elemen notif sekali aja
    const toast = document.createElement('div');
    toast.className = 'undo-toast';
    toast.setAttribute('role', 'status');
    toast.setAttribute('aria-live', 'polite');
    toast.hidden = true;
    toast.innerHTML = `
        <span class="undo-text"></span>
        <button type="button" class="undo-btn">Undo</button>
        <div class="undo-progress"></div>
    `;
    document.body.appendChild(toast);

    const text = toast.querySelector('.undo-text');

    function hideToast() {
        toast.hidden = true;
    }

    // klik Undo: batalin timer, form ga dikirim
    toast.querySelector('.undo-btn').addEventListener('click', () => {
        if (!pending) return;
        clearTimeout(pending.timer);
        pending = null;
        hideToast();
    });

    // pasang ke semua form yang punya data-confirm
    document.querySelectorAll('form[data-confirm]').forEach((form) => {
        form.addEventListener('submit', (event) => {
            event.preventDefault();

            // kalau ada hapus lain yang masih nunggu, langsung dikirim dulu
            if (pending) {
                clearTimeout(pending.timer);
                pending.form.submit();
            }

            text.textContent = form.dataset.label || 'Item will be deleted';

            // matikan notif dulu biar animasi progress-nya mulai dari awal lagi
            hideToast();
            toast.hidden = false;

            const timer = setTimeout(() => {
                const target = pending.form;
                pending = null;
                hideToast();
                // form.submit() ga ikut mancing event submit lagi, jadi ga muter
                target.submit();
            }, UNDO_MS);

            pending = { form, timer };
        });
    });
})();