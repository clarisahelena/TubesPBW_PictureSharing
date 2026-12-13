// filter tag di halaman gallery: nampilin 10 tag pertama, sisanya lewat "Show all", plus pencarian.
// tag yang lagi dipilih selalu kelihatan, biar filter yang aktif ga ketutup.
(function () {
    document.querySelectorAll('[data-tag-filter]').forEach(function (box) {
        // jumlah tag yang tampil sebelum dibuka
        var limit = parseInt(box.dataset.limit || '10', 10);

        var search = box.querySelector('[data-tag-search]');
        var toggle = box.querySelector('[data-tag-toggle]');
        var empty = box.querySelector('[data-tag-empty]');
        var chips = Array.prototype.slice.call(box.querySelectorAll('.tag-chip'));

        // status tombol Show all / Show less
        var expanded = false;

        function render() {
            var query = search.value.trim().toLowerCase();
            var matched = 0;

            chips.forEach(function (chip, index) {
                var name = chip.dataset.tagName || '';
                var isMatch = name.indexOf(query) !== -1;
                var isSelected = chip.querySelector('input').checked;

                // saat lagi nyari, semua hasil cocok ditampilin (ga dibatasi 10)
                var inLimit = expanded || query !== '' || index < limit || isSelected;

                chip.hidden = !(isMatch && inLimit);
                if (isMatch) matched++;
            });

            // tombol Show all cuma muncul kalau tag lebih banyak dari batas dan lagi ga nyari
            var needsToggle = chips.length > limit && query === '';
            toggle.hidden = !needsToggle;
            toggle.textContent = expanded ? 'Show less' : 'Show all (' + chips.length + ')';

            // pesan kalau pencarian kosong
            empty.hidden = !(query !== '' && matched === 0);
        }

        search.addEventListener('input', render);

        toggle.addEventListener('click', function () {
            expanded = !expanded;
            render();
        });

        // kalau ada checkbox yang diklik, tampilannya dihitung ulang
        box.addEventListener('change', render);

        render();
    });
})();